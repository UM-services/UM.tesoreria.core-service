package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto;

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
public class ReenvioReciboResponse {

    private String mensaje;
    private EnvioFacturacionResponse envio;
}
