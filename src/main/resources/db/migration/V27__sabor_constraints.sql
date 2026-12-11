UPDATE sabor
SET sab_nome = CONCAT('Sabor ', sab_id)
WHERE sab_nome IS NULL OR TRIM(sab_nome) = '';

UPDATE sabor
SET sab_ativo = 1
WHERE sab_ativo IS NULL;

ALTER TABLE sabor
    MODIFY sab_nome VARCHAR(100) NOT NULL,
    MODIFY sab_ativo TINYINT(1) NOT NULL DEFAULT 1;

CREATE UNIQUE INDEX uk_sabor_nome ON sabor(sab_nome);
