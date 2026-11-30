-- Permisos del reemplazo de chequeras (app Sede).
-- Base: tesium. Sólo datos de catálogo: no toca esquema ni asigna roles/usuarios.
--
-- Rollback (borra primero las asignaciones, por las FKs):
--   DELETE FROM rol_permiso     WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.reemplazo.consultar', 'chequeras.reemplazo.ejecutar', 'chequeras.reemplazo.deshacer'));
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.reemplazo.consultar', 'chequeras.reemplazo.ejecutar', 'chequeras.reemplazo.deshacer'));
--   DELETE FROM permiso WHERE clave IN ('chequeras.reemplazo.consultar', 'chequeras.reemplazo.ejecutar', 'chequeras.reemplazo.deshacer');

INSERT INTO permiso (clave, descripcion, modulo, aplicacion, activo, created, updated)
VALUES
    ('chequeras.reemplazo.consultar',
     'Consultar las chequeras reemplazadas de una persona',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.reemplazo.ejecutar',
     'Reemplazar una chequera por otra de la misma persona',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.reemplazo.deshacer',
     'Deshacer un reemplazo de chequera y restaurar la original',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);
