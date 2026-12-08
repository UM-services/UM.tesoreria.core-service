package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model;

/**
 * Resultado de verificar la consistencia entre una {@code chequera_cuota} y su
 * {@code mercado_pago_context} activo.
 */
public enum EstadoConsistencia {

    /** El contexto coincide con el par que corresponde publicar. */
    CONSISTENTE,

    /** Inconsistente, pero la verificación fue en seco: no se escribió nada. */
    INCONSISTENTE,

    /** Se actualizó la preferencia (y el contexto) con el par vigente. */
    ACTUALIZADO,

    /** No había preferencia y se creó (el contexto ya existía o se creó). */
    CREADO,

    /** La cuota no tiene contexto activo. */
    SIN_CONTEXTO,

    /** Se actualizó el contexto, pero no había preferencia emitida que refrescar. */
    SIN_PREFERENCIA,

    /** La cuota no tiene un par vencimiento/importe publicable (fecha pasada o datos incompletos). */
    SIN_VENCIMIENTO_VIGENTE,

    /** La cuota está pagada, de baja o compensada: no se reactiva su link. */
    CUOTA_NO_APLICA,

    /** No existe la cuota. */
    CUOTA_NO_ENCONTRADA,

    /** Mercado Pago no devolvió la preferencia; por política no se recrea. */
    PREFERENCIA_NO_ENCONTRADA,

    /** Falló la actualización contra Mercado Pago o no quedó persistida. */
    ERROR
}
