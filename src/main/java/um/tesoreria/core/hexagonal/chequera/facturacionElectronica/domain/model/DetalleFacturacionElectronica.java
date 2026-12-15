package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleFacturacionElectronica {

    private DelegacionFacturacionElectronica delegacion;
    private List<ReciboFacturacionElectronica> recibos;
    private List<PagoFacturacionElectronica> pagos;
}
