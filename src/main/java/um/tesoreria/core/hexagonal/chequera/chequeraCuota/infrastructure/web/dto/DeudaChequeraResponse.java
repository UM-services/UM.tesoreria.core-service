package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeudaChequeraResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 8285161457827104236L;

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
    public Map<String, Object> legacyIds() {
        Map<String, Object> ids = new LinkedHashMap<>();
        ids.put("tipoChequeraId", tipochequeraId);
        ids.put("chequeraSerieId", chequeraserieId);
        return ids;
    }
}
