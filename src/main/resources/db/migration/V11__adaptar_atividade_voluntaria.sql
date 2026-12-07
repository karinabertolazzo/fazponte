ALTER TABLE atividade_voluntaria
    MODIFY COLUMN data_atividade DATE NULL,
    MODIFY COLUMN horario_inicio TIME NULL,
    MODIFY COLUMN horario_fim TIME NULL,
    MODIFY COLUMN quantidade_vagas INT NULL;