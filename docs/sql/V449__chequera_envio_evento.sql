-- Bitácora append-only de los intentos de envío de chequeras.
-- El ledger (chequera_envio_solicitud) guarda una sola fila por chequera: el estado actual.
-- Esta tabla conserva cada transición (solicitud, reenvío, enviado, fallido, omitido) con el
-- operador y la fecha, para que la auditoría muestre cuántas veces se intentó enviar y el
-- resultado de cada intento. Sólo se inserta: nunca se actualiza ni se borra un evento.
--
-- created/updated los escribe la aplicación (Auditable); el DEFAULT queda por las dudas.

CREATE TABLE IF NOT EXISTS chequera_envio_evento (
    evento_id         BINARY(16)   NOT NULL,
    solicitud_id      BINARY(16)   NOT NULL,
    chequera_id       BIGINT       NOT NULL,
    facultad_id       INT          NOT NULL,
    tipo_chequera_id  INT          NOT NULL,
    chequera_serie_id BIGINT       NOT NULL,
    lectivo_id        INT          NULL,
    job_id            BIGINT       NULL,
    origen            VARCHAR(20)  NOT NULL,
    tipo              VARCHAR(20)  NOT NULL,
    estado            VARCHAR(30)  NOT NULL,
    intento           INT          NULL,
    operador          VARCHAR(64)  NULL,
    mensaje           VARCHAR(500) NULL,
    created           DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated           DATETIME(6)  NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (evento_id),
    KEY idx_chequera_envio_evento_chequera (chequera_id, created),
    KEY idx_chequera_envio_evento_solicitud (solicitud_id),
    KEY idx_chequera_envio_evento_job (job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Corrección de datos (una vez): tareas del masivo que quedaron ENCOLADA esperando un acuse que
-- nunca llegó porque el ledger ya tenía la chequera como ENVIADO. Se cierran como omitidas para
-- que la auditoría no las muestre como envíos pendientes para siempre.
-- Los contadores de chequera_envio_job no se recalculan (son históricos e informativos).
UPDATE chequera_envio_job_tarea t
    JOIN chequera_envio_solicitud s ON s.chequera_id = t.chequera_id
SET t.estado = 'OMITIDA',
    t.codigo = 'YA_ENVIADA',
    t.mensaje = 'Cerrada sin acuse: la chequera ya figuraba enviada',
    t.enviado = 0,
    t.finalizado = COALESCE(t.finalizado, CURRENT_TIMESTAMP(6))
WHERE t.estado = 'ENCOLADA'
  AND s.estado = 'ENVIADO';
