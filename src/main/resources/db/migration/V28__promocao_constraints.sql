UPDATE promocao
SET prm_nome = CONCAT('Promoção ', prm_id)
WHERE prm_nome IS NULL OR TRIM(prm_nome) = '';

UPDATE promocao
SET prm_percentual = 1.00
WHERE prm_percentual IS NULL OR prm_percentual <= 0;

UPDATE promocao
SET prm_data_inicio = COALESCE(prm_data_inicio, CURRENT_TIMESTAMP),
    prm_data_fim = COALESCE(prm_data_fim, DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 1 DAY)),
    prm_ativa = COALESCE(prm_ativa, 1);

ALTER TABLE promocao
    MODIFY prm_nome VARCHAR(120) NOT NULL,
    MODIFY prm_percentual DECIMAL(5,2) NOT NULL,
    MODIFY prm_data_inicio DATETIME NOT NULL,
    MODIFY prm_data_fim DATETIME NOT NULL,
    MODIFY prm_ativa TINYINT(1) NOT NULL DEFAULT 1;

CREATE UNIQUE INDEX uk_promocao_produto ON promocao(pro_id);
