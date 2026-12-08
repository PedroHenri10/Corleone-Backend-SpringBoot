UPDATE mesa
SET mes_status = 'LIVRE'
WHERE mes_status IS NULL;

UPDATE mesa
SET mes_ativo = 1
WHERE mes_ativo IS NULL;

UPDATE mesa
SET mes_dt_criacao = CURRENT_TIMESTAMP
WHERE mes_dt_criacao IS NULL;

ALTER TABLE mesa
    MODIFY mes_status ENUM('LIVRE', 'OCUPADA', 'RESERVADA', 'MANUTENCAO') NOT NULL DEFAULT 'LIVRE',
    MODIFY mes_ativo TINYINT(1) NOT NULL DEFAULT 1,
    MODIFY mes_dt_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN mes_dt_atualizacao DATETIME NULL;

UPDATE mesa
SET mes_dt_atualizacao = mes_dt_criacao
WHERE mes_dt_atualizacao IS NULL;

ALTER TABLE mesa
    MODIFY mes_dt_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD CONSTRAINT chk_mesa_numero_positivo CHECK (mes_numero > 0),
    ADD CONSTRAINT chk_mesa_capacidade_positiva CHECK (mes_capacidade IS NULL OR mes_capacidade > 0);

CREATE INDEX idx_mesa_ativo_status ON mesa (mes_ativo, mes_status);
