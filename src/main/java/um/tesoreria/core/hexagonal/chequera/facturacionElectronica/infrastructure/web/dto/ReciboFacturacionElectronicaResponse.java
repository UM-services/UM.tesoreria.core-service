package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto;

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
public class ReciboFacturacionElectronicaResponse {

    private Long facturacionElectronicaId;
    private Long chequeraPagoId;
    private Integer comprobanteId;
    private Long numeroComprobante;
    private ComprobanteResumenResponse comprobante;
    private String apellido;
    private String nombre;
    private String cuit;
    private String condicionIva;
    private BigDecimal importe;
    private String cae;
    private OffsetDateTime fechaRecibo;
    private OffsetDateTime fechaVencimientoCae;
    private Byte enviada;
    private Integer retries;
}
