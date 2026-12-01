
CREATE TABLE doacao (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    necessidade_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    quantidade DECIMAL(10, 2) NOT NULL,
    observacao TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    data_cadastro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_confirmacao TIMESTAMP NULL,

    CONSTRAINT fk_doacao_necessidade
        FOREIGN KEY (necessidade_id) REFERENCES necessidade(id),

    CONSTRAINT fk_doacao_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);
