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
public class PagoFacturacionElectronicaResponse {

    private Long chequeraPagoId;
    private Integer alternativaId;
    private OffsetDateTime fecha;
    private BigDecimal importe;
    private String idMercadoPago;
    private ProductoNombreResponse producto;
    private TipoPagoNombreResponse tipoPago;
    private ChequeraCuotaResumenResponse chequeraCuota;
}
