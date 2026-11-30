-- Rol semilla OPERADOR_SEDE (app Sede).
-- Fuente de verdad: src/main/resources/roles.yaml (sync al arrancar tesoreria-core).
-- Este script es el camino offline equivalente, para aplicar sobre `tesium` sin reiniciar.
--
-- Alcance:
--   * chequeras.*            (emisión, cobranzas, consultas y las claves nuevas de la app Sede)
--   * pagos.factura.*        (registro/consulta de facturas de compras)
--   * pagos.costos.asignar   (asignación de costos)
--   * pagos.orden_pago.consultar / .anular (consulta y anulación de órdenes de pago)
--
-- Las claves de consulta contable (Libro Mayor) se agregan cuando la pantalla se
-- monte en la app Sede y declare su permiso.

INSERT INTO `rol` (`nombre`, `descripcion`, `aplicacion`, `activo`, `created`, `updated`)
SELECT 'OPERADOR_SEDE', 'Operación de sede: chequeras, facturas de compras, costos, órdenes de pago y anulaciones', 'TESORERIA', 1, NOW(6), NOW(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `rol` WHERE `aplicacion` = 'TESORERIA' AND `nombre` = 'OPERADOR_SEDE')
;

INSERT INTO `rol_permiso` (`rol_id`, `permiso_id`, `created`, `updated`)
SELECT r.`rol_id`, p.`permiso_id`, NOW(6), NOW(6)
FROM `rol` r
JOIN `permiso` p
  ON p.`aplicacion` = 'TESORERIA'
 AND p.`activo` = 1
 AND (
      p.`clave` LIKE 'chequeras.%'
   OR p.`clave` LIKE 'pagos.factura.%'
   OR p.`clave` IN (
        'pagos.costos.asignar',
        'pagos.orden_pago.consultar',
        'pagos.orden_pago.anular'
      )
 )
WHERE r.`aplicacion` = 'TESORERIA'
  AND r.`nombre` = 'OPERADOR_SEDE'
  AND NOT EXISTS (
      SELECT 1 FROM `rol_permiso` rp
      WHERE rp.`rol_id` = r.`rol_id` AND rp.`permiso_id` = p.`permiso_id`)
;
