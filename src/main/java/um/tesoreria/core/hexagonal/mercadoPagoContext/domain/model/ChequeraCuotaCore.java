package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ChequeraCuotaCore(
        Long chequeraCuotaId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer productoId,
        Integer alternativaId,
        Integer cuotaId,
        Integer mes,
        Integer anho,
        Byte pagado,
        Byte baja,
        Byte compensada,
        OffsetDateTime vencimiento1,
        BigDecimal importe1,
        OffsetDateTime vencimiento2,
        BigDecimal importe2,
        OffsetDateTime vencimiento3,
        BigDecimal importe3,
        Object raw) {

    public String cuotaKey() {
        return facultadId + "." + tipoChequeraId + "." + chequeraSerieId + "." + productoId + "."
                + alternativaId + "." + cuotaId;
    }
}
