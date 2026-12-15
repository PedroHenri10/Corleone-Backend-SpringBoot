INSERT INTO permissao (per_nome, per_descricao, per_modulo)
SELECT 'AUDITORIA_VISUALIZAR', 'Visualizar auditoria', 'AUDITORIA'
WHERE NOT EXISTS (
    SELECT 1 FROM permissao WHERE per_nome = 'AUDITORIA_VISUALIZAR'
);

INSERT INTO role_permissao (rol_id, per_id)
SELECT r.rol_id, p.per_id
FROM role r
INNER JOIN permissao p ON p.per_nome = 'AUDITORIA_VISUALIZAR'
WHERE r.rol_nome IN ('ROLE_ADMIN', 'ROLE_GERENTE')
  AND NOT EXISTS (
      SELECT 1
      FROM role_permissao rp
      WHERE rp.rol_id = r.rol_id
        AND rp.per_id = p.per_id
  );
