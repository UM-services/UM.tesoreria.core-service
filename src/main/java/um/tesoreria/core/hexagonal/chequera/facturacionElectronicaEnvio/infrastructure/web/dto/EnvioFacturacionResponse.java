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
public class EnvioFacturacionResponse {

    private Long facturacionElectronicaId;
    private String estado;
    private int intentos;
    private OffsetDateTime proximoIntento;
    private OffsetDateTime leaseHasta;
    private int prioridad;
    private String errorCodigo;
    private String errorMensaje;
    private OffsetDateTime enviadoAt;
    private OffsetDateTime created;
    private OffsetDateTime updated;
}
