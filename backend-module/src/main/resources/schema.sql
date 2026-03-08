-- Schema para o banco H2 em memória (desenvolvimento e testes)
-- Compatível com o schema do banco de produção em db/schema.sql

CREATE TABLE IF NOT EXISTS BENEFICIO (
    ID        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    NOME      VARCHAR(100) NOT NULL,
    DESCRICAO VARCHAR(255),
    VALOR     DECIMAL(15,2) NOT NULL CHECK (VALOR >= 0),
    ATIVO     BOOLEAN DEFAULT TRUE,
    VERSION   BIGINT DEFAULT 0
);
