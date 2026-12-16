package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto;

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
public class TrabajoFacturacionResponse {

    private Long trabajoId;
    private Long chequeraPagoId;
    private String estado;
    private int intentos;
    private OffsetDateTime proximoIntento;
    private OffsetDateTime leaseHasta;
    private OffsetDateTime heartbeat;
    private Long facturacionElectronicaId;
    private String ultimoErrorCodigo;
    private String ultimoErrorMensaje;
    private OffsetDateTime creado;
    private OffsetDateTime actualizado;
    private OffsetDateTime emitido;
}
