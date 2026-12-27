-- Game Changer: modelo generico (SQLite)
-- Jogo novo = arquivo JSON novo. O codigo e as tabelas nao mudam.

PRAGMA foreign_keys = ON;

CREATE TABLE jogo (
    id   INTEGER PRIMARY KEY,
    slug TEXT NOT NULL UNIQUE,          -- ex.: 'astroneer' (usado no comando)
    nome TEXT NOT NULL
);

CREATE TABLE item (
    id         INTEGER PRIMARY KEY,
    jogo_id    INTEGER NOT NULL REFERENCES jogo(id),
    slug       TEXT NOT NULL,           -- ex.: 'chemistry-lab'
    nome       TEXT NOT NULL,           -- nome em ingles, igual ao da wiki
    nome_pt    TEXT NOT NULL,           -- nome mostrado no bot
    onde_achar TEXT,                    -- NULL = ainda nao cadastrado, ou item so de craft
    UNIQUE (jogo_id, slug)
);

-- Um item pode ter zero receitas (materia-prima), uma ou varias.
CREATE TABLE receita (
    id          INTEGER PRIMARY KEY,
    item_id     INTEGER NOT NULL REFERENCES item(id),
    bancada_id  INTEGER REFERENCES item(id),          -- NULL = feito na mao / mochila
    rende       INTEGER NOT NULL DEFAULT 1 CHECK (rende > 0),
    tempo_seg   INTEGER,                              -- NULL = nao informado
    desbloqueio TEXT                                  -- ex.: '1600 bytes'
);

CREATE TABLE receita_ingrediente (
    receita_id INTEGER NOT NULL REFERENCES receita(id),
    item_id    INTEGER NOT NULL REFERENCES item(id),
    quantidade INTEGER NOT NULL CHECK (quantidade > 0),
    PRIMARY KEY (receita_id, item_id)
);

-- O que cada pessoa ja tem. Alimenta o /falta.
CREATE TABLE inventario (
    discord_user_id TEXT NOT NULL,
    item_id         INTEGER NOT NULL REFERENCES item(id),
    quantidade      INTEGER NOT NULL CHECK (quantidade >= 0),
    PRIMARY KEY (discord_user_id, item_id)
);

CREATE TABLE dica (
    id      INTEGER PRIMARY KEY,
    jogo_id INTEGER NOT NULL REFERENCES jogo(id),
    item_id INTEGER REFERENCES item(id),              -- NULL = dica geral do jogo
    texto   TEXT NOT NULL
);

CREATE INDEX idx_receita_item ON receita(item_id);
