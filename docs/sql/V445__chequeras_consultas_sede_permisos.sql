-- Permisos de las consultas de chequeras de la app Sede (M5).
-- Base: tesium. Sólo datos de catálogo: no toca esquema ni asigna roles/usuarios.
--
-- Rollback (borra primero las asignaciones, por las FKs):
--   DELETE FROM rol_permiso     WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.consultas.emitidas', 'chequeras.consultas.registroPagos', 'chequeras.consultas.deudores'));
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.consultas.emitidas', 'chequeras.consultas.registroPagos', 'chequeras.consultas.deudores'));
--   DELETE FROM permiso WHERE clave IN ('chequeras.consultas.emitidas', 'chequeras.consultas.registroPagos', 'chequeras.consultas.deudores');

INSERT INTO permiso (clave, descripcion, modulo, aplicacion, activo, created, updated)
VALUES
    ('chequeras.consultas.emitidas',
     'Descargar la planilla de chequeras emitidas y deuda por facultad, lectivo y tipo',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.consultas.registroPagos',
     'Descargar el registro de pagos de chequeras por facultad, lectivo, tipo y sede',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.consultas.deudores',
     'Consultar los alumnos deudores de chequeras por facultad, lectivo y sede',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);
