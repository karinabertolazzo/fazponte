CREATE TABLE cartinha (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campanha_id BIGINT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    mensagem TEXT NOT NULL,
    sugestao_presente TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'DISPONIVEL',
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_cadastro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_cartinha_campanha
        FOREIGN KEY (campanha_id) REFERENCES campanha(id)
);