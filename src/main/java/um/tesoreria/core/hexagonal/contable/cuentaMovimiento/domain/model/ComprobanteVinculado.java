package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComprobanteVinculado {
    private Integer comprobanteId;
    private String descripcion;
    private Integer tipoTransaccionId;
    private Byte ordenPago;
    private Byte aplicaPendiente;
    private Byte cuentaCorriente;
    private Byte debita;
    private Long diasVigencia;
    private Byte facturacionElectronica;
    private Integer comprobanteAfipId;
    private Integer puntoVenta;
    private String letraComprobante;
}
