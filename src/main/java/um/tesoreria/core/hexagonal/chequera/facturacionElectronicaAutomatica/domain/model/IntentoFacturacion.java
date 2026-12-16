package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IntentoFacturacion {

    private Long intentoId;
    private Long trabajoId;
    private Long chequeraPagoId;
    private int numeroIntento;
    private EstadoIntentoFacturacion estado;
    private Long numeroEsperado;
    private Long numeroComprobante;
    private String cae;
    private OffsetDateTime vencimientoCae;
    private String resultado;
    private BigDecimal importe;
    private String documento;
    private String solicitud;
    private String respuesta;
    private String errorCodigo;
    private String errorMensaje;
    private OffsetDateTime fechaSolicitud;
    private OffsetDateTime fechaRespuesta;
    private OffsetDateTime creado;
    private OffsetDateTime actualizado;
}
