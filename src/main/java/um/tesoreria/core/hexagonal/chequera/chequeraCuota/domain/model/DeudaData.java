package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeudaData {

    private List<ChequeraCuota> cuotas;
    private List<DeudaPago> pagos;
    private List<DeudaTotal> totals;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeudaPago {
        private String cuotaKey;
        private BigDecimal importe;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeudaTotal {
        private BigDecimal total;
    }
}
