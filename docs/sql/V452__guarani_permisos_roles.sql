-- Seguridad del módulo Guaraní (módulo nuevo; sin legacy).
-- Fuente de verdad: src/main/resources/permisos.yaml + roles.yaml.
-- Este script es el camino offline equivalente para tesium.
--
-- Rollback:
--   DELETE FROM rol_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave LIKE 'guarani.%');
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave LIKE 'guarani.%');
--   DELETE FROM rol WHERE aplicacion = 'TESORERIA' AND nombre IN ('ADMIN_GUARANI','OPERADOR_GUARANI','OPERADOR_PREUNIVERSITARIO','CONSULTA_GUARANI');
--   DELETE FROM permiso WHERE clave LIKE 'guarani.%';

INSERT INTO `permiso` (`clave`, `descripcion`, `modulo`, `aplicacion`, `activo`, `created`, `updated`)
VALUES
    ('guarani.pendientes.consultar', 'Consultar pendientes y preinscriptos preuniversitarios', 'guarani', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('guarani.pendientes.crear', 'Capturar datos personales y altas de preuniversitarios desde Pendientes', 'guarani', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('guarani.datos_personales.consultar', 'Consultar datos personales de alumnos', 'guarani', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('guarani.beneficios.consultar', 'Consultar beneficios y requisitos', 'guarani', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('guarani.ubicaciones.administrar', 'Administrar las asociaciones de sedes Guaraní y sedes Tesium', 'guarani', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('guarani.catalogos.consultar', 'Consultar catálogos académicos de Guaraní (facultades, propuestas, ubicaciones)', 'guarani', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('guarani.matriculados.consultar', 'Consultar alumnos matriculados por facultad, sede y ciclo lectivo', 'guarani', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('guarani.cursadas.consultar', 'Consultar cursadas y materias inscriptas de un alumno', 'guarani', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('guarani.alcance.global', 'Consultar todas las facultades y sedes; sin esta clave el alcance se limita a la sede/facultad del usuario', 'guarani', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);

INSERT INTO `rol` (`nombre`, `descripcion`, `aplicacion`, `activo`, `created`, `updated`)
SELECT 'ADMIN_GUARANI', 'Administración completa del módulo Guaraní (incluye alcance global)', 'TESORERIA', 1, NOW(6), NOW(6)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `rol` WHERE `aplicacion` = 'TESORERIA' AND `nombre` = 'ADMIN_GUARANI');

INSERT INTO `rol` (`nombre`, `descripcion`, `aplicacion`, `activo`, `created`, `updated`)
SELECT 'OPERADOR_GUARANI', 'Operación y consulta diaria de Guaraní, sin altas ni administración de sedes', 'TESORERIA', 1, NOW(6), NOW(6)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `rol` WHERE `aplicacion` = 'TESORERIA' AND `nombre` = 'OPERADOR_GUARANI');

INSERT INTO `rol` (`nombre`, `descripcion`, `aplicacion`, `activo`, `created`, `updated`)
SELECT 'OPERADOR_PREUNIVERSITARIO', 'Captura y altas de preuniversitarios, con consulta de datos y catálogos', 'TESORERIA', 1, NOW(6), NOW(6)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `rol` WHERE `aplicacion` = 'TESORERIA' AND `nombre` = 'OPERADOR_PREUNIVERSITARIO');

INSERT INTO `rol` (`nombre`, `descripcion`, `aplicacion`, `activo`, `created`, `updated`)
SELECT 'CONSULTA_GUARANI', 'Consulta de Guaraní sin escritura ni administración', 'TESORERIA', 1, NOW(6), NOW(6)
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `rol` WHERE `aplicacion` = 'TESORERIA' AND `nombre` = 'CONSULTA_GUARANI');

-- ADMIN_TESORERIA: todas las claves de guarani.* (el wildcard se replica en SQL offline).
INSERT INTO `rol_permiso` (`rol_id`, `permiso_id`, `created`, `updated`)
SELECT r.`rol_id`, p.`permiso_id`, NOW(6), NOW(6)
FROM `rol` r
JOIN `permiso` p ON p.`aplicacion` = 'TESORERIA' AND p.`activo` = 1 AND p.`clave` LIKE 'guarani.%'
WHERE r.`aplicacion` = 'TESORERIA' AND r.`nombre` = 'ADMIN_TESORERIA'
  AND NOT EXISTS (SELECT 1 FROM `rol_permiso` rp WHERE rp.`rol_id` = r.`rol_id` AND rp.`permiso_id` = p.`permiso_id`);

-- ADMIN_GUARANI: todas las claves de guarani.*
INSERT INTO `rol_permiso` (`rol_id`, `permiso_id`, `created`, `updated`)
SELECT r.`rol_id`, p.`permiso_id`, NOW(6), NOW(6)
FROM `rol` r
JOIN `permiso` p ON p.`aplicacion` = 'TESORERIA' AND p.`activo` = 1 AND p.`clave` LIKE 'guarani.%'
WHERE r.`aplicacion` = 'TESORERIA' AND r.`nombre` = 'ADMIN_GUARANI'
  AND NOT EXISTS (SELECT 1 FROM `rol_permiso` rp WHERE rp.`rol_id` = r.`rol_id` AND rp.`permiso_id` = p.`permiso_id`);

-- OPERADOR_GUARANI
INSERT INTO `rol_permiso` (`rol_id`, `permiso_id`, `created`, `updated`)
SELECT r.`rol_id`, p.`permiso_id`, NOW(6), NOW(6)
FROM `rol` r
JOIN `permiso` p ON p.`aplicacion` = 'TESORERIA' AND p.`activo` = 1
 AND p.`clave` IN ('guarani.pendientes.consultar','guarani.datos_personales.consultar',
                   'guarani.beneficios.consultar','guarani.catalogos.consultar',
                   'guarani.matriculados.consultar','guarani.cursadas.consultar')
WHERE r.`aplicacion` = 'TESORERIA' AND r.`nombre` = 'OPERADOR_GUARANI'
  AND NOT EXISTS (SELECT 1 FROM `rol_permiso` rp WHERE rp.`rol_id` = r.`rol_id` AND rp.`permiso_id` = p.`permiso_id`);

-- OPERADOR_PREUNIVERSITARIO
INSERT INTO `rol_permiso` (`rol_id`, `permiso_id`, `created`, `updated`)
SELECT r.`rol_id`, p.`permiso_id`, NOW(6), NOW(6)
FROM `rol` r
JOIN `permiso` p ON p.`aplicacion` = 'TESORERIA' AND p.`activo` = 1
 AND p.`clave` IN ('guarani.pendientes.consultar','guarani.pendientes.crear',
                   'guarani.datos_personales.consultar','guarani.catalogos.consultar',
                   'guarani.cursadas.consultar')
WHERE r.`aplicacion` = 'TESORERIA' AND r.`nombre` = 'OPERADOR_PREUNIVERSITARIO'
  AND NOT EXISTS (SELECT 1 FROM `rol_permiso` rp WHERE rp.`rol_id` = r.`rol_id` AND rp.`permiso_id` = p.`permiso_id`);

-- CONSULTA_GUARANI
INSERT INTO `rol_permiso` (`rol_id`, `permiso_id`, `created`, `updated`)
SELECT r.`rol_id`, p.`permiso_id`, NOW(6), NOW(6)
FROM `rol` r
JOIN `permiso` p ON p.`aplicacion` = 'TESORERIA' AND p.`activo` = 1
 AND p.`clave` IN ('guarani.pendientes.consultar','guarani.datos_personales.consultar',
                   'guarani.beneficios.consultar','guarani.catalogos.consultar',
                   'guarani.matriculados.consultar','guarani.cursadas.consultar')
WHERE r.`aplicacion` = 'TESORERIA' AND r.`nombre` = 'CONSULTA_GUARANI'
  AND NOT EXISTS (SELECT 1 FROM `rol_permiso` rp WHERE rp.`rol_id` = r.`rol_id` AND rp.`permiso_id` = p.`permiso_id`);

-- Roles existentes que consumen /cursada vía core Feign.
INSERT INTO `rol_permiso` (`rol_id`, `permiso_id`, `created`, `updated`)
SELECT r.`rol_id`, p.`permiso_id`, NOW(6), NOW(6)
FROM `rol` r
JOIN `permiso` p ON p.`clave` = 'guarani.cursadas.consultar'
WHERE r.`aplicacion` = 'TESORERIA' AND r.`nombre` IN ('OPERADOR_CHEQUERAS','OPERADOR_SEDE')
  AND NOT EXISTS (SELECT 1 FROM `rol_permiso` rp WHERE rp.`rol_id` = r.`rol_id` AND rp.`permiso_id` = p.`permiso_id`);
