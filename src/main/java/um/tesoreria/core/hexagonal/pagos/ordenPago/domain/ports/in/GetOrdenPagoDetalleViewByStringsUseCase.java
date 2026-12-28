package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDetalleView;

import java.util.List;

public interface GetOrdenPagoDetalleViewByStringsUseCase {

    List<OrdenPagoDetalleView> findAllByStrings(List<String> conditions);

}
