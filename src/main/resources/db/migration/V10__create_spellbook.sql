-- Terreno del Circle of the Land (decide sus circle spells).
ALTER TABLE character_classes ADD COLUMN land_terrain VARCHAR(20);

-- Spells que sumó el jugador a cada clase: conocidos, preparados o en el libro del Wizard. Los que da la subclase se
-- calculan. Un extra no sigue las reglas y puede llevar una nota.
CREATE TABLE character_spells (
    character_id    UUID         NOT NULL REFERENCES characters (id) ON DELETE CASCADE,
    position        INT          NOT NULL CHECK (position >= 0),
    character_class VARCHAR(20)  NOT NULL,
    spell_id        VARCHAR(64)  NOT NULL,
    prepared        BOOLEAN      NOT NULL,
    extra           BOOLEAN      NOT NULL,
    note            VARCHAR(100),
    PRIMARY KEY (character_id, position),
    UNIQUE (character_id, character_class, spell_id)
);

-- Spell elegido para cada nivel de Mystic Arcanum (6 a 9).
CREATE TABLE character_mystic_arcanum_spells (
    character_id UUID        NOT NULL REFERENCES characters (id) ON DELETE CASCADE,
    level        INT         NOT NULL CHECK (level BETWEEN 6 AND 9),
    spell_id     VARCHAR(64) NOT NULL,
    PRIMARY KEY (character_id, level)
);
