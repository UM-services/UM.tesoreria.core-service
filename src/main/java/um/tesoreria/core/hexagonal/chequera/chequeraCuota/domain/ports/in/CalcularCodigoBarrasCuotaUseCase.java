package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Cálculo del código de barras de una cuota desde campos escalares. */
public interface CalcularCodigoBarrasCuotaUseCase {

    Resultado calcular(Solicitud solicitud);

    record Solicitud(
            Integer facultadId,
            Integer tipoChequeraId,
            Long chequeraSerieId,
            Integer productoId,
            Integer mes,
            Integer anho,
            Integer cuotaId,
            BigDecimal importe1,
            BigDecimal importe2,
            BigDecimal importe3,
            OffsetDateTime vencimiento1,
            OffsetDateTime vencimiento2,
            OffsetDateTime vencimiento3) {
    }

    record Resultado(
            String codigoBarras,
            OffsetDateTime vencimiento1,
            OffsetDateTime vencimiento2,
            OffsetDateTime vencimiento3) {
    }
}
