ALTER TABLE campanha
    ADD COLUMN modalidade VARCHAR(30) NULL,

    ADD COLUMN prazo_participacao DATETIME NULL,

    ADD COLUMN tipo_local VARCHAR(30) NULL,

    ADD COLUMN local_cidade VARCHAR(100) NULL,
    ADD COLUMN local_estado VARCHAR(2) NULL,
    ADD COLUMN local_bairro VARCHAR(100) NULL,
    ADD COLUMN local_rua VARCHAR(150) NULL,
    ADD COLUMN local_numero VARCHAR(20) NULL,
    ADD COLUMN local_complemento VARCHAR(100) NULL;