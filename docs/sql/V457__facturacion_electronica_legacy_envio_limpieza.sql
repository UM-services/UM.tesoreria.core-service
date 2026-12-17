-- Limpieza de los flags legacy de envío de facturación electrónica.
-- Aplicar SÓLO después de desplegar core, facturador, sender y frontend nuevos
-- (que ya no leen ni escriben estas columnas). Antes debe estar aplicada V456.
-- Base: tesium.
--
-- Rollback (recrear vacías; los valores históricos ya están en facturacion_electronica_envio):
--   ALTER TABLE tesium.facturacion_electronica
--     ADD COLUMN enviada TINYINT NULL,
--     ADD COLUMN retries INT NULL;

ALTER TABLE tesium.facturacion_electronica
    DROP COLUMN enviada,
    DROP COLUMN retries;
