
CREATE TABLE necessidade (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    campanha_id BIGINT NOT NULL,

    nome VARCHAR(150) NOT NULL,
    descricao TEXT,

    quantidade_necessaria DECIMAL(10, 2) NOT NULL,
    unidade_medida VARCHAR(30) NOT NULL,

    ativo BOOLEAN NOT NULL DEFAULT TRUE,

    data_cadastro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_necessidade_campanha
        FOREIGN KEY (campanha_id) REFERENCES campanha(id)
);
