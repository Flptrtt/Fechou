CREATE TABLE usuario (
                         id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         nome         VARCHAR(120) NOT NULL,
                         nome_negocio VARCHAR(120) NOT NULL,
                         email        VARCHAR(160) NOT NULL UNIQUE,
                         senha_hash   VARCHAR(100) NOT NULL,
                         telefone     VARCHAR(20)  NOT NULL,
                         criado_em    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE cliente (
                         id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         usuario_id BIGINT       NOT NULL REFERENCES usuario (id),
                         nome       VARCHAR(120) NOT NULL,
                         telefone   VARCHAR(20)  NOT NULL,
                         email      VARCHAR(160),
                         criado_em  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_cliente_usuario ON cliente (usuario_id);