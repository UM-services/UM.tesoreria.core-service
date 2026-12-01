-- Permisos de las consultas complejas de chequeras (M6).
-- Base: tesium. Sólo datos de catálogo: no toca esquema ni asigna roles/usuarios.
--
-- Rollback (borra primero las asignaciones, por las FKs):
--   DELETE FROM rol_permiso     WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.consultas.morosidad', 'chequeras.consultas.porCarrera', 'chequeras.consultas.bajasCarrera', 'chequeras.consultas.porCurso', 'chequeras.consultas.deudoresPeriodo'));
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.consultas.morosidad', 'chequeras.consultas.porCarrera', 'chequeras.consultas.bajasCarrera', 'chequeras.consultas.porCurso', 'chequeras.consultas.deudoresPeriodo'));
--   DELETE FROM permiso WHERE clave IN ('chequeras.consultas.morosidad', 'chequeras.consultas.porCarrera', 'chequeras.consultas.bajasCarrera', 'chequeras.consultas.porCurso', 'chequeras.consultas.deudoresPeriodo');

INSERT INTO permiso (clave, descripcion, modulo, aplicacion, activo, created, updated)
VALUES
    ('chequeras.consultas.morosidad',
     'Generar los reportes de morosidad mensual y global',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.consultas.porCarrera',
     'Generar el reporte de chequeras de grado por carrera',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.consultas.bajasCarrera',
     'Generar el reporte de bajas de chequeras de grado por carrera',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.consultas.porCurso',
     'Generar el reporte de chequeras de grado por curso',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.consultas.deudoresPeriodo',
     'Generar el reporte de deudores por período',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);
