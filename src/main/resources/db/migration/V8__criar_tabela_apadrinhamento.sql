CREATE TABLE apadrinhamento (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cartinha_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'APADRINHADA',
    data_apadrinhamento TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_entrega TIMESTAMP NULL,

    CONSTRAINT fk_apadrinhamento_cartinha
        FOREIGN KEY (cartinha_id)
        REFERENCES cartinha(id),

    CONSTRAINT fk_apadrinhamento_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario(id)
);