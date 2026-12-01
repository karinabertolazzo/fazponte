
CREATE TABLE atividade_voluntaria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    campanha_id BIGINT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    descricao TEXT NOT NULL,
    data_atividade DATE NOT NULL,
    horario_inicio TIME NOT NULL,
    horario_fim TIME NOT NULL,
    quantidade_vagas INT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ABERTA',
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_cadastro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_atividade_campanha
        FOREIGN KEY (campanha_id) REFERENCES campanha(id)
);
