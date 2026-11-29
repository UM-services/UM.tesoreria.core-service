package um.tesoreria.core.hexagonal.chequera.proceso.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * Proceso «emitir borradores y enviar» de una facultad y sede: encadena la emisión de los
 * borradores abiertos, la extensión de débitos y el mailing de las chequeras no enviadas.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcesoChequera {

    private Long procesoId;
    private Integer lectivoId;
    private Integer facultadId;
    private Integer geograficaId;
    /** Clase elegida (2 o 5). Si es null se emiten sólo las clases enviables (2 y 5). */
    private Integer claseChequeraId;
    private ProcesoOrigen origen;
    private boolean soloNoEnviadas;
    private boolean codigoBarras;
    private ProcesoEstado estado;
    private Long jobEmisionId;
    private Long jobDebitosId;
    private Long jobMailingId;
    private int totalBorradores;
    private int emitidasOk;
    private int emitidasOmitidas;
    private int emitidasError;
    private int debitosOk;
    private int debitosError;
    private int enviadasOk;
    private int enviadasOmitidas;
    private int enviadasError;
    private Long usuarioId;
    private String usuarioLogin;
    private OffsetDateTime heartbeat;
    private OffsetDateTime iniciado;
    private OffsetDateTime finalizado;
    private String mensaje;
}
