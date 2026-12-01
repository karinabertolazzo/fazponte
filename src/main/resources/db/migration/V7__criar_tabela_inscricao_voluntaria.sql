
CREATE TABLE inscricao_voluntaria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    atividade_voluntaria_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    data_inscricao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_resposta TIMESTAMP NULL,

    CONSTRAINT fk_inscricao_atividade
        FOREIGN KEY (atividade_voluntaria_id)
        REFERENCES atividade_voluntaria(id),

    CONSTRAINT fk_inscricao_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario(id),

    CONSTRAINT uk_inscricao_atividade_usuario
        UNIQUE (atividade_voluntaria_id, usuario_id)
);
