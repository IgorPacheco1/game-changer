-- Game Changer (SQLite)
-- As receitas ficam nos JSONs. O banco guarda so o que cada pessoa escolhe.

CREATE TABLE IF NOT EXISTS escolha_de_jogo (
    discord_user_id TEXT PRIMARY KEY,
    jogo_slug       TEXT NOT NULL
);
