package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrarResultadoEnvioRequest {

    private String leaseToken;
    private String estado;
    private String errorCodigo;
    private String errorMensaje;
    private OffsetDateTime proximoIntento;
}
