-- =====================================================================
-- P.A. automática sobre deuda vencida (política arancelaria masiva)
-- Base: tesium. Idempotente (CREATE TABLE IF NOT EXISTS).
-- Fechas de negocio: DATETIME(6).
--
-- No modifica chequera_cuota ni agrega índices sobre ella: la selección de
-- candidatas usa la consulta existente por (facultad, tipo, serie, alternativa)
-- y filtra en memoria. Un índice nuevo, si hiciera falta, va en una migración
-- posterior (V452) con EXPLAIN sobre datos reales.
--
-- Rollback:
--   DELETE FROM rol_permiso WHERE permiso_id IN
--       (SELECT permiso_id FROM permiso WHERE clave LIKE 'chequeras.politica.%');
--   DELETE FROM permiso WHERE clave LIKE 'chequeras.politica.%';
--   DROP TABLE IF EXISTS politica_arancelaria_detalle;
--   DROP TABLE IF EXISTS politica_arancelaria_job_tarea;
--   DROP TABLE IF EXISTS politica_arancelaria_job;
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. Corrida masiva
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS politica_arancelaria_job (
    job_id               BIGINT        NOT NULL AUTO_INCREMENT,
    lectivo_id           INT           NOT NULL,
    facultad_id          INT           NULL,
    geografica_id        INT           NULL,
    estado               VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    dry_run              TINYINT(1)    NOT NULL DEFAULT 1,
    plazo_dias           INT           NOT NULL DEFAULT 10,
    alcance_importes     VARCHAR(20)   NOT NULL DEFAULT 'SOLO_TERCERO',
    usar_referencia      TINYINT(1)    NOT NULL DEFAULT 1,
    marcar_manual        TINYINT(1)    NOT NULL DEFAULT 1,
    total_tareas         INT           NOT NULL DEFAULT 0,
    tareas_ok            INT           NOT NULL DEFAULT 0,
    tareas_omitidas      INT           NOT NULL DEFAULT 0,
    tareas_error         INT           NOT NULL DEFAULT 0,
    tareas_pendientes    INT           NOT NULL DEFAULT 0,
    cuotas_evaluadas     INT           NOT NULL DEFAULT 0,
    cuotas_actualizadas  INT           NOT NULL DEFAULT 0,
    cuotas_omitidas      INT           NOT NULL DEFAULT 0,
    cuotas_error         INT           NOT NULL DEFAULT 0,
    importe3_incremento  DECIMAL(20,4) NOT NULL DEFAULT 0,
    usuario_id           BIGINT        NULL,
    usuario_login        VARCHAR(50)   NULL,
    heartbeat            DATETIME(6)   NULL,
    iniciado             DATETIME(6)   NULL,
    finalizado           DATETIME(6)   NULL,
    mensaje              VARCHAR(500)  NULL,
    ultima_persona_id    DECIMAL(19,0) NULL,
    created              DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated              DATETIME(6)   NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (job_id),
    KEY idx_politica_job_estado (estado),
    KEY idx_politica_job_lectivo (lectivo_id, facultad_id, geografica_id),
    KEY idx_politica_job_corrida (dry_run, created)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 2. Tarea por persona
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS politica_arancelaria_job_tarea (
    tarea_id             BIGINT        NOT NULL AUTO_INCREMENT,
    job_id               BIGINT        NOT NULL,
    persona_id           DECIMAL(19,0) NOT NULL,
    documento_id         INT           NOT NULL,
    estado               VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    cuotas_evaluadas     INT           NOT NULL DEFAULT 0,
    cuotas_actualizadas  INT           NOT NULL DEFAULT 0,
    cuotas_omitidas      INT           NOT NULL DEFAULT 0,
    cuotas_error         INT           NOT NULL DEFAULT 0,
    mensaje              VARCHAR(500)  NULL,
    finalizado           DATETIME(6)   NULL,
    PRIMARY KEY (tarea_id),
    UNIQUE KEY uk_politica_tarea (job_id, persona_id, documento_id),
    KEY idx_politica_tarea_estado (job_id, estado, tarea_id),
    CONSTRAINT fk_politica_tarea_job
        FOREIGN KEY (job_id) REFERENCES politica_arancelaria_job (job_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 3. Detalle antes/después por cuota
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS politica_arancelaria_detalle (
    detalle_id            BIGINT        NOT NULL AUTO_INCREMENT,
    job_id                BIGINT        NOT NULL,
    tarea_id              BIGINT        NULL,
    chequera_cuota_id     BIGINT        NULL,
    cuota_key             VARCHAR(60)   NULL,
    persona_id            DECIMAL(19,0) NULL,
    documento_id          INT           NULL,
    estado                VARCHAR(20)   NOT NULL,  -- OK / OMITIDA / ERROR
    motivo                VARCHAR(60)   NULL,
    importe3_antes        DECIMAL(20,4) NULL,
    importe3_despues      DECIMAL(20,4) NULL,
    vencimiento3_antes    DATETIME(6)   NULL,
    vencimiento3_despues  DATETIME(6)   NULL,
    manual_antes          TINYINT(1)    NULL,
    manual_despues        TINYINT(1)    NULL,
    referencia_key        VARCHAR(60)   NULL,
    regla                 VARCHAR(20)   NULL,      -- MISMO_PRODUCTO / ARANCEL_50 / LEGACY / SIN_REFERENCIA
    valor_referencia      DECIMAL(20,4) NULL,
    created               DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (detalle_id),
    KEY idx_politica_detalle_job (job_id, estado, detalle_id),
    KEY idx_politica_detalle_tarea (tarea_id),
    KEY idx_politica_detalle_cuota (chequera_cuota_id),
    CONSTRAINT fk_politica_detalle_job
        FOREIGN KEY (job_id) REFERENCES politica_arancelaria_job (job_id) ON DELETE CASCADE,
    CONSTRAINT fk_politica_detalle_tarea
        FOREIGN KEY (tarea_id) REFERENCES politica_arancelaria_job_tarea (tarea_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- 4. Permisos (fuente de verdad: permisos.yaml; este seed es el camino offline)
-- ---------------------------------------------------------------------
INSERT INTO permiso (clave, descripcion, modulo, aplicacion, activo, created, updated)
VALUES
    ('chequeras.politica.consultar', 'Consultar corridas y detalle de P.A. masiva', 'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.politica.ejecutar',  'Aplicar P.A. a un documento y ejecutar/cancelar corridas masivas', 'chequeras', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);

INSERT INTO rol_permiso (rol_id, permiso_id, created, updated)
SELECT r.rol_id, p.permiso_id, NOW(6), NOW(6)
FROM rol r
JOIN permiso p
  ON p.aplicacion = 'TESORERIA'
 AND p.activo = 1
 AND p.clave LIKE 'chequeras.politica.%'
WHERE r.aplicacion = 'TESORERIA'
  AND r.nombre IN ('ADMIN_TESORERIA', 'OPERADOR_CHEQUERAS', 'OPERADOR_SEDE')
  AND NOT EXISTS (
      SELECT 1 FROM rol_permiso rp
      WHERE rp.rol_id = r.rol_id AND rp.permiso_id = p.permiso_id
  );
