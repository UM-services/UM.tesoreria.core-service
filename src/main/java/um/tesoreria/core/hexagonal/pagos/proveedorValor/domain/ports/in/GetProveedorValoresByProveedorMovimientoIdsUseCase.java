package um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValorReferencia;

import java.util.List;

public interface GetProveedorValoresByProveedorMovimientoIdsUseCase {

    List<ProveedorValorReferencia> getProveedorValores(List<Long> proveedorMovimientoIds);
}
