package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContratoFacturaResponse {
    private Long contratofacturaId;
    private Long contratoId;
    private Integer comprobanteId;
    private Integer prefijo;
    private Long numerocomprobante;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime fecha;
    private BigDecimal importe;
    private Byte pendiente;
    private Byte excluido;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime acreditacion;
    private Integer envio;
    private String cbu;
    private LocalDateTime created;
    private LocalDateTime updated;
}
