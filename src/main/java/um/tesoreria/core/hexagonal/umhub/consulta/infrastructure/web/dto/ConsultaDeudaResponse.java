package um.tesoreria.core.hexagonal.umhub.consulta.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultaDeudaResponse {
    private String numeroDocumento;
    private Integer cuotas;
    private BigDecimal deuda;
    private List<DeudaChequeraResponse> deudas;
    private List<VencimientoResponse> vencimientos;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeudaChequeraResponse {
        private BigDecimal personaId;
        private Integer documentoId;
        private Integer facultadId;
        private String facultad;
        private Integer tipochequeraId;
        private String tipochequera;
        private Long chequeraserieId;
        private Integer lectivoId;
        private String lectivo;
        private Integer alternativaId;
        private BigDecimal total;
        private BigDecimal deuda;
        private Integer cuotas;
        private Long chequeraId;

        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        private OffsetDateTime vencimiento1;

        private BigDecimal importe1;

        @JsonAnyGetter
        public java.util.Map<String, Object> legacyIds() {
            java.util.Map<String, Object> ids = new java.util.LinkedHashMap<>();
            ids.put("tipoChequeraId", tipochequeraId);
            ids.put("chequeraSerieId", chequeraserieId);
            return ids;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VencimientoResponse {
        private Long chequeraCuotaId;
        private Long mercadoPagoContextId;
        private String producto;
        private String periodo;
        private String vencimiento;
        private BigDecimal importe;
        private String initPoint;
    }
}
