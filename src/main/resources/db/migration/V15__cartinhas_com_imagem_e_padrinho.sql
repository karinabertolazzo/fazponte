-- Cartinha passa a ter imagem e o padrinho que a escolheu.
-- A mensagem deixa de ser obrigatória (a cartinha pode ser só a imagem).
ALTER TABLE cartinha MODIFY COLUMN mensagem TEXT NULL;

ALTER TABLE cartinha ADD COLUMN imagem_url VARCHAR(500) NULL;
ALTER TABLE cartinha ADD COLUMN padrinho_id BIGINT NULL;
ALTER TABLE cartinha ADD COLUMN padrinho_nome VARCHAR(150) NULL;
ALTER TABLE cartinha ADD COLUMN padrinho_telefone VARCHAR(20) NULL;
ALTER TABLE cartinha ADD COLUMN data_apadrinhamento DATETIME NULL;

CREATE INDEX idx_cartinha_padrinho ON cartinha (padrinho_id);
CREATE INDEX idx_cartinha_campanha_status ON cartinha (campanha_id, status);