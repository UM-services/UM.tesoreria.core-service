package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model;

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
public class ComprobanteFacturacion {

    private Integer comprobanteId;
    private String descripcion;
    private byte facturacionElectronica;
    private Integer comprobanteAfipId;
    private Integer puntoVenta;
}
