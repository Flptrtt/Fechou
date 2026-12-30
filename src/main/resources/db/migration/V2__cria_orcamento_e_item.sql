CREATE TABLE orcamento (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id    BIGINT         NOT NULL REFERENCES usuario (id),
    cliente_id    BIGINT         NOT NULL REFERENCES cliente (id),
    numero        INTEGER        NOT NULL,
    titulo        VARCHAR(120)   NOT NULL,
    status        VARCHAR(20)    NOT NULL,
    validade      DATE           NOT NULL,
    desconto      NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (desconto >= 0),
    observacoes   TEXT,
    token         VARCHAR(64) UNIQUE,
    criado_em     TIMESTAMPTZ    NOT NULL DEFAULT now(),
    enviado_em    TIMESTAMPTZ,
    respondido_em TIMESTAMPTZ,
    versao        BIGINT         NOT NULL DEFAULT 0,
    UNIQUE (usuario_id, numero)
);

CREATE TABLE item_orcamento (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    orcamento_id   BIGINT         NOT NULL REFERENCES orcamento (id) ON DELETE CASCADE,
    posicao        INTEGER        NOT NULL,
    descricao      VARCHAR(255)   NOT NULL,
    quantidade     NUMERIC(10, 2) NOT NULL CHECK (quantidade > 0),
    unidade        VARCHAR(20)    NOT NULL,
    valor_unitario NUMERIC(12, 2) NOT NULL CHECK (valor_unitario >= 0)
);

CREATE INDEX idx_orcamento_cliente ON orcamento (cliente_id);
CREATE INDEX idx_item_orcamento ON item_orcamento (orcamento_id);
