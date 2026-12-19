# DnDApp – Server

Backend de una app de character sheets de D&D. El cliente es una app Android (Jetpack Compose) que vive en **otro repo, en Windows**; este server corre en WSL. El contrato entre ambos es la API REST (ver "Contrato con la app").

## Stack

- Kotlin 2.3 + Spring Boot 4.1 (Web MVC, Data JPA, Validation, Actuator), Java 21
- PostgreSQL 16, migraciones con Flyway (`src/main/resources/db/migration`)
- Gradle (Kotlin DSL), Docker Compose para levantar db + app

## Comandos

Gradle requiere JDK 21 local (WSL Fedora: `sudo dnf install java-21-openjdk-devel`) y Docker (Testcontainers levanta Postgres para los tests). Para solo correr el server alcanza con Docker.

Todo pasa por el `Makefile` (`make` sin argumentos lista los targets):

```bash
make build          # lo mismo que el CI: compila, tests, ktlint, detekt y coverage mínimo (80%)
make test           # tests; filtrar con: make test T='*CharacterTest*'
make lint           # ktlint + detekt
make format         # autoformatea con ktlint
make coverage       # reporte en build/reports/kover/html
make dev            # dev en Docker: db + app en localhost:8081 (Swagger en /swagger-ui.html)
make run            # app con Gradle contra la db de dev, en localhost:8082 (iteración rápida)
make psql           # consola en la db de dev
make openapi        # guarda el spec de dev en build/openapi.json (para la app Android)
make prod-status    # estado de prod y commit desplegado (prod-logs, deployer-logs, backups)
```

Este repo vive en la carpeta CharacterSheet junto a `app/`, `prod/` y `backups/` (ver el CLAUDE.md de esa carpeta). Prod y dev son proyectos de compose distintos (`dndapp` / `dndapp-dev`), con volúmenes de base separados.

Con el perfil `dev`, el spec OpenAPI está en `/v3/api-docs` y Swagger UI en `/swagger-ui.html` (apagados fuera de dev).

## Arquitectura: hexagonal (ports & adapters)

La "MVC" de Spring vive solo en el adapter de entrada web: el controller es un adapter, el "view" son los DTOs JSON. La lógica de D&D va en el dominio.

```
com.valsagnapps.dndapp
├── domain/                  # Kotlin puro: modelos, reglas de D&D, value objects. SIN Spring, SIN JPA.
├── application/
│   ├── port/inbound/        # casos de uso (interfaces): CreateCharacterUseCase, ...
│   ├── port/outbound/       # lo que la app necesita del exterior: CharacterRepository, ...
│   └── service/             # implementaciones de los casos de uso (sin anotaciones de Spring)
├── adapter/
│   ├── inbound/web/         # @RestController, request/response DTOs, mappers DTO <-> dominio
│   └── outbound/persistence/ # @Entity JPA, Spring Data repos, adapters que implementan port/outbound
└── config/                  # wiring de beans (los services se registran acá con @Bean), seguridad, etc.
```

`Character` (crear y obtener) es el slice de referencia: copiar su estructura para features nuevas.

Reglas:
- Las dependencias apuntan hacia adentro: `adapter -> application -> domain`. El dominio no importa nada de `org.springframework` ni `jakarta.persistence`.
- Las entidades JPA **no** son el modelo de dominio. Siempre mapear en el adapter de persistencia.
- Los DTOs web no salen del paquete `adapter/inbound/web`.
- Los controllers no tienen lógica: validan input, llaman a un puerto de entrada, mapean la respuesta.
- Errores: excepciones de dominio -> `ProblemDetail` en `ApiExceptionHandler`. Los `require()` del dominio salen como 400.
- Estas reglas están verificadas con Konsist en `architecture/ArchitectureTest.kt`. Si un test de arquitectura falla, se arregla el código, no el test.
- Reglas derivadas (modificadores de habilidad, bonus de competencia, CA, etc.) se calculan en el dominio, no se persisten salvo que haya una razón explícita.

## Reglas y catálogo de D&D

- Edición **5e 2014**. El catálogo (clases, y después subclases, features, ...) vive en el dominio como código (enums con su mecánica), no como datos en la base: tiene lógica.
- Cada elemento del catálogo lleva su `Source` (libro). Por ahora solo `PHB`; sumar un libro = agregar entradas, no cambiar la estructura.
- Textos: el contenido del SRD puede ir completo; lo que no es SRD (la mayoría de las subclases del PHB) va con mecánica completa y un resumen propio, nunca el texto literal del libro.
- **Multiclase desde el modelo**: `Character.classes` es una lista de `ClassLevel` (sin clases repetidas, suma de niveles 1–20). La primera es la clase inicial: es la que da las salvaciones. `level` se calcula como la suma; la app hoy permite una sola clase.
- **Competencias de clase** (`ClassProficiencies`): armaduras, armas y herramientas se **calculan** de las clases, no se persisten. La clase inicial da las completas; las demás, las reducidas de multiclase (tabla del PHB). Las armas sueltas que ya cubre `SIMPLE`/`MARTIAL` se descartan al sumar. Las elecciones de herramientas (instrumentos del Bard, artisan's tools del Monk) se exponen como `ToolChoice` (cantidad + grupos), sin guardar qué eligió el jugador.
- **Skills de clase: solo sugerencia.** Cada clase expone su `SkillChoice` (cantidad y opciones; en multiclase, la reducida). No se valida contra las skills marcadas: trasfondo, raza y dotes también dan skills y todavía no están modeladas.
- **Subclases** (`Subclass`): opcionales por `ClassLevel` (puede no tener aunque tenga el nivel); se eligen desde `CharacterClass.subclassLevel` (Cleric/Sorcerer/Warlock 1, Druid/Wizard 2, el resto 3). Elegir una de otra clase o por debajo del nivel es 400. Al reemplazar las clases (`Character.withClasses`) la subclase se conserva si la clase sigue y le alcanza el nivel; si cambia la clase o baja del nivel, **el server la borra sola** (decisión del usuario: sin pasos extra en la app).
- **Features de clase y subclase** (`ClassFeature`, datos en `domain/features/`, un archivo por clase con sus subclases): id estable (`CLERIC_CHANNEL_DIVINITY`, `LIFE_DISCIPLE_OF_LIFE`: prefijo de la clase o subclase), nivel de clase en que se gana, `summary` propio (lo que muestra la app) y `srdText` con el texto completo del SRD 5.1 solo si la feature es SRD. Lo que mejora con el nivel (usos, daño, CR) va en **una sola** feature con el detalle en el resumen. Las "features" que son solo elegir la subclase (Divine Domain, Ranger Archetype) no se cargan. `ClassLevel.features` devuelve las ganadas hasta su nivel (clase + subclase, por nivel) y van en `classes[i].features` del personaje. Todas las clases y subclases del PHB tienen features, y `ClassFeatureTest` lo exige: al sumar una subclase (otro libro) hay que cargarle sus features en el mismo cambio.
- Texto SRD: se toma de una fuente del SRD 5.1 (la API `dnd5eapi.co/api/2014`), nunca de memoria. Las opciones a elegir (Fighting Style, Hunter's Prey, ...) van dentro del texto de la feature que las agrupa.
- El catálogo se expone en `GET /api/v1/classes` (clases con nivel de subclase y subclases, con nombre y `Source`) para que la app no duplique reglas.
- El HP máximo se carga a mano (promedio o dados, lo decide el jugador): se persiste, no se calcula.
- **Combate** (`HitPoints`, `CombatService`, `CombatController`): el estado de HP (actual, temporales y `DeathSaves`) es un value object con las reglas de daño, curación, death saves y revivir; se persiste. El `LifeStatus` no se guarda: sale del HP y de los death saves (3 fallos, muerto; 3 éxitos, estable), así que el jugador corrige el estado marcando y desmarcando puntos. Lo que el estado no permite ahora (curar a un muerto, ...) tira `CombatActionNotAllowedException` → 409. CA, iniciativa y velocidad se calculan en `Character` con dos valores manuales que se persisten hasta que existan equipo y razas: `armorClassOverride` y `baseSpeed`. Alert (+5 a la iniciativa) se suma cuando entren los feats. Decisiones en `../docs/features/combate.md`.
- **Recursos** (`Resource`, `Uses`, `CharacterResource`, `ResourceService`, `ResourceController`): un recurso con usos es una entidad propia, distinta de la feature. Cada `ClassFeature` lleva `actionType` (null si es pasiva), `resource` (el que gasta o da) y `uses` solo si **da** el recurso (Channel Divinity, no Turn Undead), con la fórmula del máximo (fija, por nivel con `atLevel(...)`, modificador con mínimo 1, por nivel de clase) y la recarga. `Character.resources` los calcula de las features ganadas: si varias clases dan el mismo (Channel Divinity de Cleric y Paladin), no se suman, vale el mayor máximo y la recarga más corta; uno sin límite (Rage al 20, Wild Shape al 20) no se lleva. Se persisten solo los **usados** (`character_resources`, filas con used > 0, recortados al máximo); el recurso que ya no tiene se descarta al guardar. `ClassFeatureTest` exige que todo `Resource` lo dé alguna feature y que las features solo gasten recursos de su clase. Lo que no entra en la fórmula (recuperar 1 uso al tirar iniciativa, Arcane Recovery a cambio de slots) queda en el texto. Decisiones en `../docs/features/recursos.md`.
- **Descansos** (`Rest.kt`, `HitDice`, `RestService`, `RestingController`; no `RestController`, que choca con la anotación de Spring): `shortRest` y `longRest` son extensiones de `Character`. Los Hit Dice se agrupan por tamaño de dado (no por clase: Fighter y Paladin comparten los d10) y se persisten solo los **usados** (`character_hit_dice`, recortados al total). El short rest recibe dado → cuántos y el total de la tirada sin la CON; el server suma la CON por dado y, como solo tiene el total, aplica el mínimo de 0 al total. Valida que la tirada sea posible (entre `n` y la suma de las caras). El long rest recupera la mitad de los dados totales (mínimo 1), primero los más grandes. Muerto o muriendo no descansa (409); estable en 0 HP sí, pero no gasta dados.
- **Exhaustion e inspiration** (`Exhaustion`, `CharacterCombat.kt`, `ConditionService`, `ConditionController`): exhaustion es un nivel de 0 a 6 que se persiste, con los efectos numéricos calculados: velocidad a la mitad desde 2 (al final, después de los bonus de clase), HP máximo a la mitad desde 4 y velocidad 0 desde 5. Las desventajas no se modelan. El máximo a la mitad vive en `HitPoints` (`maxHalved`, `effectiveMax`): `max` sigue siendo el que cargó el jugador y es lo que se guarda; `Character` exige que `maxHalved` coincida con la exhaustion, así que se cambia con `withExhaustion` y el adapter de persistencia lo arma con `Exhaustion.halvesHitPointMax`. Al reducir el tope, el HP actual baja con él; al devolverlo, no sube. **Exhaustion 6 es muerte**: `Character.lifeStatus` (no `hitPoints.status`) da `DEAD`; el daño no le hace nada y curar, temporales, death saves y revivir dan 409 (`changeHitPoints`), igual que descansar. Se sale bajando el nivel. El long rest baja un nivel antes de llenar el HP (de 4 a 3, el HP vuelve al máximo entero). Inspiration es un booleano.
- **Spellcasting: slots** (`Spellcasting.kt` con `SpellcastingRules`, `CharacterSpellcasting.kt`, `SpellcastingService`, `SpellcastingController`): `Character.spellcasting` es null si ninguna clase lanza spells (todavía): Paladin y Ranger desde el 2, Eldritch Knight y Arcane Trickster solo con su subclase. Cada clase lanzadora tiene su atributo, CD (8 + PB + mod) y ataque (PB + mod). Los slots salen de la tabla del lanzador completo (que es la de multiclase): con **una sola** clase lanzadora se usa su nivel redondeado hacia arriba (Paladin 5 = 3, Eldritch Knight 7 = 3); con varias, la suma de multiclase hacia abajo (completos + mitad + tercio). El Warlock no suma: tiene **Pact Magic** aparte (cantidad y nivel de slot por nivel de Warlock) y **Mystic Arcanum** (6.º a 9.º, en los niveles 11/13/15/17, una vez por long rest). Se persisten solo los **usados**: `character_spell_slots` (nivel → usados > 0), `pact_slots_used` y `character_mystic_arcanum` (niveles usados), recortados al guardar. El short rest recupera el Pact Magic; el long rest, todo. Arcane Recovery, Sorcery Points y Natural Recovery siguen siendo recursos (`recoveryResources` los señala) y los slots que recuperan se marcan a mano, sin validar. Decisiones en `../docs/features/spellcasting.md`.
- **Catálogo de spells** (`Spell`, datos en `domain/spells/`, `SpellCatalogService`, `SpellController`): los 361 spells del PHB 2014 en `SpellCatalog.all`, ordenados por nivel y nombre. Los 319 del SRD 5.1 (`SrdSpells0.kt` a `SrdSpells9.kt`) están **generados** con `scripts/gen_srd_spells.py` desde `src/2014/en/5e-SRD-Spells.json` de [5e-bits/5e-database](https://github.com/5e-bits/5e-database) (texto plano: sin markdown, filas de tabla en líneas con " · ", "At Higher Levels." al final): no editarlos a mano salvo para corregir un error del SRD, y si se regeneran, que el formato no cambie. Los 42 que no son SRD (`PhbSpells.kt`) van con mecánica completa y `summary` propio. `GET /spells` devuelve la lista sin texto (la app filtra); `GET /spells/{id}`, el detalle. El SRD 5.1 es CC-BY-4.0: la app muestra la atribución en Ajustes.
- **Spellbook** (`Spellbook.kt` con `SpellbookRules` y `SpellListRules`, `CharacterSpellbook.kt`, datos de subclase en `domain/spells/SubclassSpells.kt`, `SpellbookService`, `SpellbookController`): cada clase lanzadora tiene su `Spellbook` dentro de `SpellcastingClass`. `SpellPreparation` dice cómo: KNOWN (Bard, Ranger, Sorcerer, Warlock, Eldritch Knight, Arcane Trickster), PREPARED (Cleric, Druid, Paladin: agregar es preparar, sacar es despreparar) o SPELLBOOK (Wizard: agregar copia al libro sin preparar; se prepara aparte). `Character.spells` son los `CharacterSpell` que sumó el jugador (clase, spell, preparado, extra, nota); los de dominio, juramento, círculo (con `ClassLevel.landTerrain`), Light del Light Domain y Mage Hand del Arcane Trickster se calculan (`alwaysPrepared`) y no cuentan. El server **valida** al agregar: nivel máximo de la clase sola (`maxSpellLevel`), lista de la clase (EK y AT usan la del Wizard; el Warlock suma la ampliada del patrón), escuelas de EK y AT (salvo 1 spell libre a 3, 8, 14 y 20), límites de cantrips, conocidos y preparados (mod + nivel, Paladin mod + mitad, mínimo 1). Fuera de la lista: Magical Secrets (cuentan como conocidos), Additional Magical Secrets de Lore y el cantrip de Druid de Acolyte of Nature (no cuentan). El libro del Wizard no tiene tope. Una regla violada tira `SpellbookRuleException` → 409 con `reason` (`SpellbookViolation`). Un spell **extra** no valida nada más que no esté repetido, no cuenta y siempre está listo; lleva una nota opcional (100 caracteres). Si baja de nivel, los spells se conservan aunque pasen el máximo (la cuenta lo muestra). Se persisten en `character_spells` (con `position`) solo los de clases que lanzan y que existen en el catálogo (`keptSpells`); el spell de cada Mystic Arcanum, en `character_mystic_arcanum_spells`. `SubclassSpellsTest` verifica que cada spell de subclase exista y sea del nivel que corresponde. Decisiones en `../docs/features/spellcasting.md`.
- El plan de clases por slices y su estado están en `../docs/features/clases.md`.

## Testing

Objetivo: buen coverage, con la pirámide bien armada.
- **Dominio**: unit tests puros (sin Spring), rápidos y exhaustivos. Acá van la mayoría de los tests.
- **Servicios de aplicación**: unit tests con los puertos de salida falseados (fakes en memoria como `InMemoryCharacterRepository`, preferidos a mocks).
- **Web**: `@WebMvcTest` por controller (status codes, validación, forma del JSON).
- **Persistencia**: `@DataJpaTest` contra Postgres real vía `TestcontainersConfiguration`, no H2, para que las migraciones de Flyway se prueben de verdad.
- Builders de test con defaults en `domain/Fixtures.kt` (`character(...)`, `abilityScores(...)`).
- Coverage con Kover, mínimo 80% de líneas (falla el build). No bajar el umbral para que pase.
- Todo cambio de comportamiento viene con su test. Nombres de test descriptivos en backticks: ``fun `level up increases proficiency bonus at level 5`()``.

## Base de datos

- Nunca modificar una migración ya commiteada; siempre crear una nueva `V<n>__descripcion.sql`.
- `ddl-auto: validate`: el esquema lo manda Flyway, Hibernate solo valida.

## Contrato con la app

- El contrato que consume la app está en `../docs/api.md` (en la raíz de CharacterSheet). Todo PR que cambie la API lo actualiza.
- Endpoints versionados bajo `/api/v1/...`.
- Todo endpoint nuevo bajo `/api` lleva su request en la colección de Postman (`postman/collections/DnDApp/<Nombre>.request.yaml`, con `url: "{{baseUrl}}/api/..."`, un script con `pm.test` y `order` para ubicarlo). `PostmanCollectionTest` falla si la colección y los endpoints no coinciden. Environments en `postman/environments` (dev 8081, run 8082, prod 8080).
- Cambios que rompan el contrato (renombrar/quitar campos, cambiar tipos) requieren nueva versión o coordinación explícita con la app Android.

## Despliegue y seguridad

- "Prod" es la PC del usuario (Windows + Docker Desktop + WSL Fedora), usada por una sola persona desde su celular vía Tailscale.
- La app publica solo en `127.0.0.1:8080`; se expone al tailnet con `tailscale serve --bg 8080` (HTTPS con certificado válido, solo dispositivos del tailnet).
- **No hay autenticación a nivel app a propósito**: el límite de seguridad es Tailscale. Nunca publicar puertos en `0.0.0.0` ni usar `tailscale funnel` (eso lo abriría a internet). Si eso cambia, hay que agregar auth antes.

### Deploy automático (`deploy/`)

- Prod corre desde un checkout **separado** en `../prod`, al lado de este repo (nunca editarlo a mano). Este repo (`server/`) es solo para desarrollo.
- El contenedor `dndapp-deployer` revisa `main` cada 5 minutos. Si hay un commit nuevo y su check `build` del CI pasó, hace backup de la base, `git reset --hard` al commit y `docker compose up -d --build --wait`. Si el deploy falla, vuelve al commit anterior (las migraciones aplicadas **no** se revierten: para eso está el backup).
- Polling en vez de runner self-hosted porque el repo es público: GitHub nunca ejecuta código en la PC.
- Logs: `docker logs -f dndapp-deployer-deployer-1`.
- Cambios en `deploy/` no se autoaplican: después de mergearlos, `docker compose -f deploy/compose.yaml up -d --build` desde el checkout de prod.
- Backups: `pg_dump -Fc` antes de cada deploy en `../backups` (se guardan los últimos 14). Están en el mismo disco: protegen de una migración mala, no de que se muera el disco. Para restaurar (desde el checkout de prod):
  ```bash
  docker compose stop app
  docker compose exec -T db pg_restore -U app -d app --clean --if-exists < ../backups/<archivo>.dump
  docker compose start app
  ```

### Flujo de trabajo

- `main` está protegida: todo cambio entra por PR con el CI en verde. Mergear a `main` = deployar a prod.
- Trabajar en ramas (`feature/...`, `fix/...`) y nunca pushear directo a `main`.
- Cambios de esquema: pensar que el deploy aplica la migración sola. Preferir migraciones aditivas (agregar columnas/tablas) antes que destructivas.

## Secretos

- Las contraseñas van en `secrets/` (gitignored): `prod_db_password.txt` y `dev_db_password.txt`, y se montan como Docker secrets en `/run/secrets/`. Spring las lee con `configtree`.
- Nunca commitear `secrets/`, `.env`, ni hardcodear credenciales en `application.yaml`.

## Convenciones

- Código e identificadores en inglés; commits y docs pueden ir en español.
- Estilo: ktlint (`intellij_idea`, ver `.editorconfig`) + detekt (`config/detekt/detekt.yml`). No suprimir warnings sin motivo.
- Commits chicos y enfocados.
- CI: `.github/workflows/ci.yml` corre `./gradlew build` en cada push/PR.
