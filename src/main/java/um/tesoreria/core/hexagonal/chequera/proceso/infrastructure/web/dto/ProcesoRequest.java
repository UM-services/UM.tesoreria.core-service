package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.dto;

import java.util.List;

/**
 * Pedido del proceso encadenado. Un proceso por cada par facultad + sede; pares distintos pueden
 * correr en paralelo.
 */
public record ProcesoRequest(Integer lectivoId,
                             List<ParRequest> pares,
                             Integer claseChequeraId,
                             Boolean soloNoEnviadas,
                             Boolean codigoBarras,
                             String origen) {

    public record ParRequest(Integer facultadId, Integer geograficaId) {
    }
}
