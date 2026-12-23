-- Permisos del slice de morosidad de Guaraní (int_sq_morosos / int_sq_morosos_ext).
-- Fuente de verdad: src/main/resources/permisos.yaml.
-- Camino offline equivalente para tesium.
--
-- Rollback:
--   DELETE FROM rol_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('guarani.morosidad.consultar','guarani.morosidad.administrar'));
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('guarani.morosidad.consultar','guarani.morosidad.administrar'));
--   DELETE FROM permiso WHERE clave IN ('guarani.morosidad.consultar','guarani.morosidad.administrar');

INSERT INTO `permiso` (`clave`, `descripcion`, `modulo`, `aplicacion`, `activo`, `created`, `updated`)
VALUES
    ('guarani.morosidad.consultar', 'Consultar la morosidad registrada en Guaraní (int_sq_morosos e int_sq_morosos_ext)', 'guarani', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('guarani.morosidad.administrar', 'Registrar, actualizar y eliminar la morosidad de Guaraní alimentada por tesorería', 'guarani', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);

-- ADMIN_TESORERIA y ADMIN_GUARANI usan el wildcard guarani.* definido en su rol.
INSERT INTO `rol_permiso` (`rol_id`, `permiso_id`, `created`, `updated`)
SELECT r.`rol_id`, p.`permiso_id`, NOW(6), NOW(6)
FROM `rol` r
JOIN `permiso` p ON p.`aplicacion` = 'TESORERIA' AND p.`activo` = 1
 AND p.`clave` IN ('guarani.morosidad.consultar','guarani.morosidad.administrar')
WHERE r.`aplicacion` = 'TESORERIA' AND r.`nombre` IN ('ADMIN_TESORERIA','ADMIN_GUARANI')
  AND NOT EXISTS (SELECT 1 FROM `rol_permiso` rp WHERE rp.`rol_id` = r.`rol_id` AND rp.`permiso_id` = p.`permiso_id`);
