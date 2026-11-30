-- Permisos de las consultas de Chequera de la app Sede: chequeras por persona y
-- estado sin persona.
-- Base: tesium. Sólo datos de catálogo: no toca esquema ni asigna roles/usuarios.
--
-- Rollback (borra primero las asignaciones, por las FKs):
--   DELETE FROM rol_permiso     WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.porPersona.consultar', 'chequeras.estadoSinPersona.consultar'));
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.porPersona.consultar', 'chequeras.estadoSinPersona.consultar'));
--   DELETE FROM permiso WHERE clave IN ('chequeras.porPersona.consultar', 'chequeras.estadoSinPersona.consultar');

INSERT INTO permiso (clave, descripcion, modulo, aplicacion, activo, created, updated)
VALUES
    ('chequeras.porPersona.consultar',
     'Consultar todas las chequeras de una persona',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.estadoSinPersona.consultar',
     'Consultar el estado en PDF de una chequera sin titular',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);
