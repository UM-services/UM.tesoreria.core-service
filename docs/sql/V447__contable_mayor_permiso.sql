-- Permiso de consulta del Libro Mayor para la app Sede (M7).
-- Base: tesium. Sólo datos de catálogo; el rol OPERADOR_SEDE lo recibe por
-- roles.yaml al reiniciar core (o por la asignación manual de abajo).
--
-- Rollback:
--   DELETE FROM rol_permiso     WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave = 'contable.mayor.consultar');
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave = 'contable.mayor.consultar');
--   DELETE FROM permiso WHERE clave = 'contable.mayor.consultar';

INSERT INTO permiso (clave, descripcion, modulo, aplicacion, activo, created, updated)
VALUES
    ('contable.mayor.consultar',
     'Consultar el Libro Mayor y exportar sus movimientos',
     'contable', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);

-- Asignación al rol de sede (idempotente).
INSERT INTO rol_permiso (rol_id, permiso_id, created, updated)
SELECT r.rol_id, p.permiso_id, NOW(6), NOW(6)
FROM rol r
JOIN permiso p ON p.clave = 'contable.mayor.consultar'
WHERE r.nombre = 'OPERADOR_SEDE'
ON DUPLICATE KEY UPDATE updated = NOW(6);
