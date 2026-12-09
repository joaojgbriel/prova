-- Estrutura do banco da Loja Web (PostgreSQL).
-- Executado pelo AplicacaoListener toda vez que a aplicação inicia.
-- "IF NOT EXISTS" evita erro quando as tabelas já existem.

CREATE TABLE IF NOT EXISTS usuario (
    id    SERIAL PRIMARY KEY,
    nome  VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,
    ativo BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS produto (
    id        SERIAL PRIMARY KEY,
    nome      VARCHAR(100)  NOT NULL,
    descricao VARCHAR(255),
    preco     NUMERIC(10,2) NOT NULL CHECK (preco >= 0),
    ativo     BOOLEAN       NOT NULL DEFAULT TRUE,
    icone     VARCHAR(10)
);

CREATE TABLE IF NOT EXISTS pedido (
    id         SERIAL PRIMARY KEY,
    usuario_id INTEGER       NOT NULL REFERENCES usuario (id),
    data_hora  TIMESTAMP     NOT NULL,
    total      NUMERIC(10,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS pedido_item (
    id             SERIAL PRIMARY KEY,
    pedido_id      INTEGER       NOT NULL REFERENCES pedido (id),
    produto_id     INTEGER       NOT NULL REFERENCES produto (id),
    quantidade     INTEGER       NOT NULL CHECK (quantidade > 0),
    preco_unitario NUMERIC(10,2) NOT NULL
);
