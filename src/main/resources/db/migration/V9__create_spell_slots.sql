-- Slots gastados por nivel de spell (1 a 9). Solo los niveles con alguno gastado: el máximo sale de las clases.
CREATE TABLE character_spell_slots (
    character_id UUID NOT NULL REFERENCES characters (id) ON DELETE CASCADE,
    level        INT  NOT NULL CHECK (level BETWEEN 1 AND 9),
    used         INT  NOT NULL CHECK (used > 0),
    PRIMARY KEY (character_id, level)
);

-- Niveles de Mystic Arcanum (6 a 9) usados desde el último long rest.
CREATE TABLE character_mystic_arcanum (
    character_id UUID NOT NULL REFERENCES characters (id) ON DELETE CASCADE,
    level        INT  NOT NULL CHECK (level BETWEEN 6 AND 9),
    PRIMARY KEY (character_id, level)
);

-- Slots de Pact Magic gastados.
ALTER TABLE characters ADD COLUMN pact_slots_used INT NOT NULL DEFAULT 0 CHECK (pact_slots_used >= 0);
