package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReciboFacturacionElectronica {

    private Long facturacionElectronicaId;
    private Long chequeraPagoId;
    private Integer comprobanteId;
    private Long numeroComprobante;
    private String comprobanteDescripcion;
    private Integer comprobantePuntoVenta;
    private String apellido;
    private String nombre;
    private String cuit;
    private String condicionIva;
    private BigDecimal importe;
    private String cae;
    private OffsetDateTime fechaRecibo;
    private OffsetDateTime fechaVencimientoCae;
    private EstadoEnvioFacturacion estadoEnvio;
    private Integer intentosEnvio;
    private OffsetDateTime proximoIntentoEnvio;
    private OffsetDateTime enviadoAt;
    private String errorEnvioCodigo;
    private String errorEnvioMensaje;
    private OffsetDateTime actualizadoEnvio;
}
