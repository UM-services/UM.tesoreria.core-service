package um.tesoreria.core.client.tesoreria.facturador;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class FacturadorEmitirResponse {

    private String resultado;
    private String cae;
    @JsonProperty("vencimiento_cae")
    private String vencimientoCae;
    @JsonProperty("numero_comprobante")
    private Long numeroComprobante;
}
