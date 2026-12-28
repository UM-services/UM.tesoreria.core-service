package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface CreateChequeraPagoSolicitudUseCase {

    Long createChequeraPago(Request request);

    record Request(
            Long chequeraCuotaId,
            Integer facultadId,
            Integer tipoChequeraId,
            Long chequeraSerieId,
            Integer productoId,
            Integer alternativaId,
            Integer cuotaId,
            Integer orden,
            Integer mes,
            Integer anho,
            OffsetDateTime fecha,
            OffsetDateTime acreditacion,
            BigDecimal importe,
            Integer tipoPagoId,
            String idMercadoPago,
            String archivo) {
    }
}
