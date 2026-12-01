-- Permisos y rol semilla de Contratados (menú Contratos de prjGestion.vbp).
-- Fuente de verdad: src/main/resources/permisos.yaml + src/main/resources/roles.yaml
-- (sync al arrancar tesoreria-core). Este script es el camino offline equivalente.
--
-- Alcance del rol OPERADOR_CONTRATOS:
--   * contratados.*  (contratos, ajustes, planilla, facturación, excluidos y Santander)
--
-- Rollback:
--   DELETE FROM rol_permiso     WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave LIKE 'contratados.%');
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave LIKE 'contratados.%');
--   DELETE FROM rol WHERE aplicacion = 'TESORERIA' AND nombre = 'OPERADOR_CONTRATOS';
--   DELETE FROM permiso WHERE clave LIKE 'contratados.%';

INSERT INTO `permiso` (`clave`, `descripcion`, `modulo`, `aplicacion`, `activo`, `created`, `updated`)
VALUES
    ('contratados.contrato.consultar', 'Consultar contratos de personal contratado, sus períodos y cursos asignados', 'contratados', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('contratados.contrato.editar', 'Alta, edición y baja de contratos y de cursos asignados', 'contratados', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('contratados.ajuste.ejecutar', 'Previsualizar y aplicar el ajuste masivo de cánones', 'contratados', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('contratados.ajuste.exportar', 'Generar la planilla de alta de beneficiarios (Generar Río)', 'contratados', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('contratados.planilla.descargar', 'Descargar la planilla mensual de contratados', 'contratados', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('contratados.factura.consultar', 'Consultar facturas de contratos, pendientes y envíos', 'contratados', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('contratados.factura.editar', 'Cargar, anular y eliminar facturas de contratos y administrar la delegación de beneficiario', 'contratados', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('contratados.excluidos.editar', 'Cargar y quitar exclusiones de facturas de contratados', 'contratados', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('contratados.santander.generar', 'Previsualizar y generar el archivo Santander de contratados', 'contratados', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('contratados.santander.anular', 'Anular un envío Santander de contratados', 'contratados', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);

INSERT INTO `rol` (`nombre`, `descripcion`, `aplicacion`, `activo`, `created`, `updated`)
SELECT 'OPERADOR_CONTRATOS',
       'Operación de contratados: contratos, ajustes, facturación, exclusiones y envíos',
       'TESORERIA', 1, NOW(6), NOW(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rol` WHERE `aplicacion` = 'TESORERIA' AND `nombre` = 'OPERADOR_CONTRATOS')
;

INSERT INTO `rol_permiso` (`rol_id`, `permiso_id`, `created`, `updated`)
SELECT r.`rol_id`, p.`permiso_id`, NOW(6), NOW(6)
FROM `rol` r
JOIN `permiso` p
  ON p.`aplicacion` = 'TESORERIA'
 AND p.`activo` = 1
 AND p.`clave` LIKE 'contratados.%'
WHERE r.`aplicacion` = 'TESORERIA'
  AND r.`nombre` = 'OPERADOR_CONTRATOS'
  AND NOT EXISTS (
      SELECT 1 FROM `rol_permiso` rp
      WHERE rp.`rol_id` = r.`rol_id` AND rp.`permiso_id` = p.`permiso_id`)
;
