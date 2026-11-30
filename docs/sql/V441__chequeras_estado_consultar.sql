-- Permiso de la pantalla Estado de Chequera (app Sede, reutiliza la vista de externo-consulta).
-- Base: tesium. Sólo datos de catálogo: no toca esquema ni asigna roles/usuarios.
--
-- La pantalla mantiene la restricción de externo-consulta: si el usuario no tiene
-- asignaciones (facultad/sede/clase de chequera), no puede ver el estado.
--
-- Rollback (borra primero las asignaciones, por las FKs):
--   DELETE FROM rol_permiso     WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave = 'chequeras.estado.consultar');
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave = 'chequeras.estado.consultar');
--   DELETE FROM permiso WHERE clave = 'chequeras.estado.consultar';

INSERT INTO permiso (clave, descripcion, modulo, aplicacion, activo, created, updated)
VALUES
    ('chequeras.estado.consultar',
     'Consultar el estado de una chequera, sus cuotas y su PDF',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);
