package um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorDatosFacturaPendiente;

import java.util.Collection;
import java.util.List;

public interface GetProveedoresDatosFacturaPendienteUseCase {

    List<ProveedorDatosFacturaPendiente> getDatosByProveedorIds(Collection<Integer> proveedorIds);

}
