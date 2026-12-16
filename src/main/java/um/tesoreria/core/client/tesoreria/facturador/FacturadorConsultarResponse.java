package um.tesoreria.core.client.tesoreria.facturador;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class FacturadorConsultarResponse {

    private boolean encontrado;
    private String mensaje;
    private Long numeroComprobante;
    private String cae;
    private String vencimientoCae;
    private String resultado;
    private BigDecimal importe;
    private String documento;
}
