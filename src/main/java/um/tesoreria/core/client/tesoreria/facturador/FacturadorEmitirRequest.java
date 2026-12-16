package um.tesoreria.core.client.tesoreria.facturador;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class FacturadorEmitirRequest {

    @JsonProperty("tipo_documento")
    private Integer tipoDocumento;
    private String documento;
    @JsonProperty("tipo_afip")
    private Integer tipoAfip;
    @JsonProperty("punto_venta")
    private Integer puntoVenta;
    private BigDecimal total;
    private BigDecimal neto;
    @JsonProperty("id_condicion_iva")
    private Integer idCondicionIva;
}
