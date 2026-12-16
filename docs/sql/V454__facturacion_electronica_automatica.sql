-- Facturación electrónica automática: cola persistente de trabajos e historial de intentos.
-- Base: tesium. No modifica facturacion_electronica (tabla final de recibos emitidos).
--
-- Rollback:
--   DROP TABLE IF EXISTS tesium.facturacion_electronica_intento;
--   DROP TABLE IF EXISTS tesium.facturacion_electronica_trabajo;

CREATE TABLE IF NOT EXISTS tesium.facturacion_electronica_trabajo (
    trabajo_id                     BIGINT      NOT NULL AUTO_INCREMENT,
    chequera_pago_id               BIGINT      NOT NULL,
    estado                         VARCHAR(20) NOT NULL,
    intentos                       INT         NOT NULL DEFAULT 0,
    proximo_intento                DATETIME(6) NULL,
    lease_hasta                    DATETIME(6) NULL,
    heartbeat                      DATETIME(6) NULL,
    facturacion_electronica_id     INT         NULL,
    ultimo_error_codigo            VARCHAR(50) NULL,
    ultimo_error_mensaje           VARCHAR(500) NULL,
    emitido                        DATETIME(6) NULL,
    created                        DATETIME(6) NULL,
    updated                        DATETIME(6) NULL,
    PRIMARY KEY (trabajo_id),
    UNIQUE KEY uk_fe_trabajo_chequera_pago (chequera_pago_id),
    KEY idx_fe_trabajo_estado_proximo (estado, proximo_intento),
    KEY idx_fe_trabajo_lease (estado, lease_hasta)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS tesium.facturacion_electronica_intento (
    intento_id                     BIGINT       NOT NULL AUTO_INCREMENT,
    trabajo_id                     BIGINT       NOT NULL,
    chequera_pago_id               BIGINT       NOT NULL,
    numero_intento                 INT          NOT NULL,
    estado                         VARCHAR(20)  NOT NULL,
    numero_esperado                BIGINT       NULL,
    numero_comprobante             BIGINT       NULL,
    cae                            VARCHAR(30)  NULL,
    vencimiento_cae                DATETIME(6)  NULL,
    resultado                      VARCHAR(10)  NULL,
    importe                        DECIMAL(16,2) NULL,
    documento                      VARCHAR(20)  NULL,
    solicitud                      TEXT         NULL,
    respuesta                      TEXT         NULL,
    error_codigo                   VARCHAR(50)  NULL,
    error_mensaje                  VARCHAR(500) NULL,
    fecha_solicitud                DATETIME(6)  NOT NULL,
    fecha_respuesta                DATETIME(6)  NULL,
    created                        DATETIME(6)  NULL,
    updated                        DATETIME(6)  NULL,
    PRIMARY KEY (intento_id),
    UNIQUE KEY uk_fe_intento_trabajo_numero (trabajo_id, numero_intento),
    KEY idx_fe_intento_pago (chequera_pago_id),
    KEY idx_fe_intento_estado (estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
