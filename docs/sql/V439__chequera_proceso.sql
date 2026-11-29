-- Chequeras: proceso encadenado «emitir borradores y enviar» por facultad y sede.
-- Base: tesium. Idempotente (CREATE TABLE IF NOT EXISTS). Fechas: DATETIME(6).
--
-- chequera_alcance_lock: un bloqueo por (lectivo, facultad, sede) para todo el circuito de
-- chequeras. Permite que dos operadores trabajen en paralelo sobre pares distintos y serializa
-- el mismo par entre proceso combinado, generación y envío.
--
-- chequera_proceso: estado del encadenado EMISIÓN -> EXTENDER_DÉBITOS -> MAILING. No reemplaza a
-- los jobs hijos: guarda sus ids y los contadores agregados.

CREATE TABLE IF NOT EXISTS chequera_alcance_lock (
    lock_id         BIGINT       NOT NULL AUTO_INCREMENT,
    lectivo_id      INT          NOT NULL,
    facultad_id     INT          NOT NULL,
    geografica_id   INT          NOT NULL,
    tipo            VARCHAR(20)  NOT NULL,
    ref_id          BIGINT       NULL,
    usuario_login   VARCHAR(50)  NULL,
    created         DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated         DATETIME(6)  NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (lock_id),
    UNIQUE KEY uk_chequera_alcance (lectivo_id, facultad_id, geografica_id),
    KEY idx_chequera_alcance_tipo (tipo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS chequera_proceso (
    proceso_id          BIGINT       NOT NULL AUTO_INCREMENT,
    lectivo_id          INT          NOT NULL,
    facultad_id         INT          NOT NULL,
    geografica_id       INT          NOT NULL,
    clase_chequera_id   INT          NULL,
    origen              VARCHAR(20)  NOT NULL DEFAULT 'ENVIO',
    solo_no_enviadas    TINYINT(1)   NOT NULL DEFAULT 1,
    codigo_barras       TINYINT(1)   NOT NULL DEFAULT 0,
    estado              VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE',
    job_emision_id      BIGINT       NULL,
    job_debitos_id      BIGINT       NULL,
    job_mailing_id      BIGINT       NULL,
    total_borradores    INT          NOT NULL DEFAULT 0,
    emitidas_ok         INT          NOT NULL DEFAULT 0,
    emitidas_omitidas   INT          NOT NULL DEFAULT 0,
    emitidas_error      INT          NOT NULL DEFAULT 0,
    debitos_ok          INT          NOT NULL DEFAULT 0,
    debitos_error       INT          NOT NULL DEFAULT 0,
    enviadas_ok         INT          NOT NULL DEFAULT 0,
    enviadas_omitidas   INT          NOT NULL DEFAULT 0,
    enviadas_error      INT          NOT NULL DEFAULT 0,
    usuario_id          BIGINT       NULL,
    usuario_login       VARCHAR(50)  NULL,
    heartbeat           DATETIME(6)  NULL,
    iniciado            DATETIME(6)  NULL,
    finalizado          DATETIME(6)  NULL,
    mensaje             VARCHAR(500) NULL,
    created             DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated             DATETIME(6)  NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (proceso_id),
    KEY idx_chequera_proceso_estado (estado),
    KEY idx_chequera_proceso_alcance (lectivo_id, facultad_id, geografica_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
