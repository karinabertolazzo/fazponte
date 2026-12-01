CREATE TABLE campanha (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    ong_id BIGINT NOT NULL,

    titulo VARCHAR(150) NOT NULL,
    descricao TEXT NOT NULL,

    data_inicio DATE NOT NULL,
    data_fim DATE,

    status VARCHAR(30) NOT NULL DEFAULT 'RASCUNHO',

    imagem_url VARCHAR(500),

    ativo BOOLEAN NOT NULL DEFAULT TRUE,

    data_cadastro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_campanha_ong
        FOREIGN KEY (ong_id) REFERENCES ong(id)
);