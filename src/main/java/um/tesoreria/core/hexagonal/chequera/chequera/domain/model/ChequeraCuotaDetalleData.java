package um.tesoreria.core.hexagonal.chequera.chequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraCuotaDetalleData {

    private ChequeraCuotaData cuota;
    private String productoNombre;
    private List<ChequeraPagoData> pagos;
    private MercadoPagoContextData mercadoPagoContext;

}
