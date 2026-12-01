
-- Adiciona os tipos de campanha e participação.
-- Os valores padrão preservam a compatibilidade com campanhas já cadastradas.

ALTER TABLE campanha
    ADD COLUMN tipo_campanha VARCHAR(50) NOT NULL
        DEFAULT 'OUTRAS_ACOES_SOCIAIS',
    ADD COLUMN tipo_participacao VARCHAR(20) NOT NULL
        DEFAULT 'AMBOS';
