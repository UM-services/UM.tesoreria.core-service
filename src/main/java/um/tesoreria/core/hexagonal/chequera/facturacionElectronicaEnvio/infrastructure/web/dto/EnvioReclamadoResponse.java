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
public class EnvioReclamadoResponse {

    private Long facturacionElectronicaId;
    private String estado;
    private int intentos;
    private String leaseToken;
    private OffsetDateTime leaseHasta;
    private int prioridad;
    private OffsetDateTime proximoIntento;
}
