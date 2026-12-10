package um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Un evento del historial de una chequera.
 *
 * <p>Los campos son opcionales según {@link #tipo}: {@code ENVIO} usa estado/origen/job/intentos/mensaje;
 * {@code IMPRESION} usa operador/referencia/beca/cuotas; {@code CONTROL} usa cantidad y el rango
 * {@code fecha}-{@code fechaHasta}.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditoriaEvento {

    private AuditoriaEventoTipo tipo;
    /** Detalle de la transición del ledger (SOLICITUD, REENVIO, ENVIADO, FALLIDO, OMITIDO). */
    private String subtipo;
    private OffsetDateTime fecha;
    private OffsetDateTime fechaHasta;
    private String estado;
    private String origen;
    private Long jobId;
    private String operador;
    private Integer intentos;
    private String mensaje;
    private Integer cantidad;
    private Long referenciaId;
    /** Beca registrada en el snapshot de impresión (sólo {@code IMPRESION}). */
    private BigDecimal becaPorcentaje;
    private String becaResolucion;
    private OffsetDateTime becaFecha;
    private List<AuditoriaCuota> cuotas;

}
