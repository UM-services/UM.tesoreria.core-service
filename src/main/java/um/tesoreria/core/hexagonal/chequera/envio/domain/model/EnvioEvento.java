package um.tesoreria.core.hexagonal.chequera.envio.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Un intento del envío de una chequera, en una bitácora append-only.
 *
 * <p>El ledger guarda una sola fila por chequera (el estado actual); esta bitácora conserva cada
 * transición con su resultado, el operador que la disparó y la fecha, para que la auditoría pueda
 * mostrar cuántas veces se intentó enviar y cómo terminó cada intento.</p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnvioEvento {

    private UUID eventoId;
    private UUID solicitudId;
    private Long chequeraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer lectivoId;
    private Long jobId;
    private String origen;
    private EnvioEventoTipo tipo;
    private EnvioSolicitudEstado estado;
    private Integer intento;
    /** Login del operador que disparó la acción; nulo cuando la disparó el sistema. */
    private String operador;
    private String mensaje;
    private OffsetDateTime created;

}
