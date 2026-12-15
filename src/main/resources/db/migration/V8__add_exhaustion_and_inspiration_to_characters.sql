-- Nivel de exhaustion (0 a 6) e inspiration. El efecto de la exhaustion en el HP máximo no se guarda: max_hit_points
-- sigue siendo el que cargó el jugador y el server calcula la mitad.
ALTER TABLE characters ADD COLUMN exhaustion INT NOT NULL DEFAULT 0 CHECK (exhaustion BETWEEN 0 AND 6);
ALTER TABLE characters ADD COLUMN inspiration BOOLEAN NOT NULL DEFAULT FALSE;
