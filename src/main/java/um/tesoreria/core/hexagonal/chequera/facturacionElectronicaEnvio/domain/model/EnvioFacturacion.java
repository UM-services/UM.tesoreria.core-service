package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model;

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
public class EnvioFacturacion {

    private Long facturacionElectronicaId;
    private EstadoEnvioFacturacion estado;
    private int intentos;
    private OffsetDateTime proximoIntento;
    private OffsetDateTime leaseHasta;
    private String leaseToken;
    private int prioridad;
    private String errorCodigo;
    private String errorMensaje;
    private OffsetDateTime enviadoAt;
    private OffsetDateTime created;
    private OffsetDateTime updated;
}
