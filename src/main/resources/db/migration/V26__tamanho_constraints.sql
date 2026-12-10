UPDATE tamanho
SET tam_nome = CONCAT('Tamanho ', tam_id)
WHERE tam_nome IS NULL OR TRIM(tam_nome) = '';

UPDATE tamanho
SET tam_fator_preco = 1.00
WHERE tam_fator_preco IS NULL;

UPDATE tamanho
SET tam_ativo = 1
WHERE tam_ativo IS NULL;

ALTER TABLE tamanho
    MODIFY tam_nome VARCHAR(50) NOT NULL,
    MODIFY tam_fator_preco DECIMAL(5,2) NOT NULL,
    MODIFY tam_ativo TINYINT(1) NOT NULL DEFAULT 1;

CREATE UNIQUE INDEX uk_tamanho_nome ON tamanho(tam_nome);
