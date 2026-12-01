-- Permisos de las consultas de Pendientes de la app Sede.
-- Base: tesium. Sólo datos de catálogo: no toca esquema ni asigna roles/usuarios.
--
-- Rollback (borra primero las asignaciones, por las FKs):
--   DELETE FROM rol_permiso     WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.pendientes.grado', 'chequeras.pendientes.preuniversitario'));
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.pendientes.grado', 'chequeras.pendientes.preuniversitario'));
--   DELETE FROM permiso WHERE clave IN ('chequeras.pendientes.grado', 'chequeras.pendientes.preuniversitario');

INSERT INTO permiso (clave, descripcion, modulo, aplicacion, activo, created, updated)
VALUES
    ('chequeras.pendientes.grado',
     'Consultar los alumnos de grado sin chequera',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.pendientes.preuniversitario',
     'Consultar los alumnos preuniversitarios sin chequera',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);
