package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model;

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
public class PagoFacturacionElectronica {

    private Long chequeraPagoId;
    private Integer alternativaId;
    private OffsetDateTime fecha;
    private BigDecimal importe;
    private String idMercadoPago;
    private String productoNombre;
    private String tipoPagoNombre;
    private Integer cuotaMes;
    private Integer cuotaAnho;
    private OffsetDateTime cuotaVencimiento1;
    private BigDecimal cuotaImporte1;
}
