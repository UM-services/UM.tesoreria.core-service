-- Un pago no puede tener más de una factura electrónica. Es la defensa final contra la
-- doble emisión cuando el chequeo de idempotencia de la aplicación corre en paralelo
-- (cron + disparo manual, o dos instancias del facturador).
--
-- Base: tesium. No se aplica automáticamente (ddl-auto: none).
--
-- Verificar el nombre real de la columna antes de aplicar (el campo no declara @Column):
--   SHOW COLUMNS FROM facturacion_electronica LIKE '%chequera%';
--
-- Verificar duplicados ANTES de crear el índice. Si devuelve filas, NO borrarlas: son
-- comprobantes fiscales; resolverlos en el circuito administrativo (nota de crédito /
-- anulación) y documentar cada caso. El índice falla si quedan duplicados.
--   SELECT chequera_pago_id, COUNT(*) AS repeticiones, MIN(facturacion_electronica_id) AS conservar
--     FROM facturacion_electronica
--    GROUP BY chequera_pago_id
--   HAVING COUNT(*) > 1;
--
-- Si la columna se llama chequeraPagoId (camelCase), ajustar el nombre en ambas líneas.

ALTER TABLE facturacion_electronica
    ADD UNIQUE KEY uk_facturacion_electronica_chequera_pago (chequera_pago_id);
