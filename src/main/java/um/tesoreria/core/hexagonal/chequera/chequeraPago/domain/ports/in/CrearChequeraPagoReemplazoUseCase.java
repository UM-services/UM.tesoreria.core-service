package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface CrearChequeraPagoReemplazoUseCase {

    void crear(Solicitud solicitud);

    record Solicitud(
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
            String path,
            String archivo,
            String observaciones,
            Long archivoBancoId,
            Long archivoBancoIdAcreditacion,
            Integer verificador,
            Integer tipoPagoId) {
    }
}
