package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDetalleView;

import java.util.List;

public interface OrdenPagoDetalleViewRepository {

    List<OrdenPagoDetalleView> findAllByStrings(List<String> conditions);

}
