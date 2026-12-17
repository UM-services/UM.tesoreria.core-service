package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumenEnvioFacturacionResponse {

    private long total;
    private long pendientes;
    private long enviando;
    private long enviadas;
    private long errorTransitorio;
    private long errorDefinitivo;
    private long prioritarios;
    private EnvioFacturacionResponse pendienteMasAntiguo;
    private OffsetDateTime proximoIntento;
    private OffsetDateTime ultimoEnviadoAt;
    private EnvioFacturacionResponse ultimoError;
    private List<EnvioFacturacionResponse> ultimosErrores;
}
