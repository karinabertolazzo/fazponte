CREATE TABLE programacao_campanha (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    campanha_id BIGINT NOT NULL,

    data_evento DATE NOT NULL,
    horario_inicio TIME NOT NULL,
    horario_fim TIME NOT NULL,

    ativo BOOLEAN NOT NULL DEFAULT TRUE,

    data_cadastro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_programacao_campanha
        FOREIGN KEY (campanha_id) REFERENCES campanha(id),

    CONSTRAINT uk_programacao_campanha_data
        UNIQUE (campanha_id, data_evento)
);