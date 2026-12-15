package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto;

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
public class DetalleFacturacionElectronicaResponse {

    private DelegacionResponse delegacion;
    private List<ReciboFacturacionElectronicaResponse> recibos;
    private List<PagoFacturacionElectronicaResponse> pagos;
}
