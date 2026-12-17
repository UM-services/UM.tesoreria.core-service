-- Envío de facturas electrónicas: cola persistente, leases y resultado del envío.
-- Base: tesium. Reemplaza los flags legacy enviada/retries de facturacion_electronica.
-- Backfill: facturas ya enviadas quedan ENVIADA; el resto PENDIENTE.
--
-- Rollback:
--   DROP TABLE IF EXISTS tesium.facturacion_electronica_envio;

CREATE TABLE IF NOT EXISTS tesium.facturacion_electronica_envio (
    facturacion_electronica_id BIGINT       NOT NULL,
    estado                      VARCHAR(20)  NOT NULL,
    intentos                    INT          NOT NULL DEFAULT 0,
    proximo_intento             DATETIME(6)  NULL,
    lease_hasta                 DATETIME(6)  NULL,
    lease_token                 VARCHAR(36)  NULL,
    prioridad                   TINYINT      NOT NULL DEFAULT 0,
    error_codigo                VARCHAR(64)  NULL,
    error_mensaje               VARCHAR(512) NULL,
    enviado_at                  DATETIME(6)  NULL,
    created                     DATETIME(6)  NULL,
    updated                     DATETIME(6)  NULL,
    PRIMARY KEY (facturacion_electronica_id),
    KEY idx_fe_envio_claim (estado, prioridad, proximo_intento, lease_hasta, facturacion_electronica_id),
    KEY idx_fe_envio_enviado (estado, enviado_at),
    KEY idx_fe_envio_updated (estado, updated)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO tesium.facturacion_electronica_envio
    (facturacion_electronica_id, estado, intentos, prioridad, enviado_at, created, updated)
SELECT fe.facturacion_electronica_id,
       CASE WHEN fe.enviada = 1 THEN 'ENVIADA' ELSE 'PENDIENTE' END,
       COALESCE(fe.retries, 0),
       0,
       CASE WHEN fe.enviada = 1 THEN COALESCE(fe.updated, fe.created, NOW(6)) ELSE NULL END,
       COALESCE(fe.created, NOW(6)),
       COALESCE(fe.updated, fe.created, NOW(6))
FROM tesium.facturacion_electronica fe
LEFT JOIN tesium.facturacion_electronica_envio envio
       ON envio.facturacion_electronica_id = fe.facturacion_electronica_id
WHERE envio.facturacion_electronica_id IS NULL;
