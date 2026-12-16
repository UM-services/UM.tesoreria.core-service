package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model;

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
public class RespuestaConsultaFacturacion {

    private boolean encontrado;
    private String mensaje;
    private Long numeroComprobante;
    private String cae;
    private String vencimientoCae;
    private String resultado;
    private BigDecimal importe;
    private String documento;
}
