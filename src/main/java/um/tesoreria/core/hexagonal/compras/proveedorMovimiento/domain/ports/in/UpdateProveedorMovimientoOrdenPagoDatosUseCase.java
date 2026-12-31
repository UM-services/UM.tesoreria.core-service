package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;

import java.util.Optional;

public interface UpdateProveedorMovimientoOrdenPagoDatosUseCase {

    Optional<ProveedorMovimientoOrdenPago> updateDatos(Long proveedorMovimientoId,
                                                       String nombreBeneficiario,
                                                       String concepto);
}
