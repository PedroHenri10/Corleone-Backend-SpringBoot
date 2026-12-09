UPDATE pagamento
SET fpg_requer_troco = 1
WHERE fpg_requer_troco IS NULL;

UPDATE pagamento
SET fpg_ativo = 1
WHERE fpg_ativo IS NULL;

UPDATE pagamento
SET fpg_nome = CONCAT('Forma ', fpg_id)
WHERE fpg_nome IS NULL OR TRIM(fpg_nome) = '';

ALTER TABLE pagamento
    MODIFY fpg_nome VARCHAR(60) NOT NULL,
    MODIFY fpg_requer_troco TINYINT(1) NOT NULL DEFAULT 1,
    MODIFY fpg_ativo TINYINT(1) NOT NULL DEFAULT 1,
    ADD COLUMN fpg_dt_criacao DATETIME NULL,
    ADD COLUMN fpg_dt_atualizacao DATETIME NULL;

UPDATE pagamento
SET fpg_dt_criacao = CURRENT_TIMESTAMP
WHERE fpg_dt_criacao IS NULL;

UPDATE pagamento
SET fpg_dt_atualizacao = fpg_dt_criacao
WHERE fpg_dt_atualizacao IS NULL;

ALTER TABLE pagamento
    MODIFY fpg_dt_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    MODIFY fpg_dt_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP;

CREATE UNIQUE INDEX uk_pagamento_nome ON pagamento (fpg_nome);
CREATE INDEX idx_pagamento_ativo ON pagamento (fpg_ativo);
