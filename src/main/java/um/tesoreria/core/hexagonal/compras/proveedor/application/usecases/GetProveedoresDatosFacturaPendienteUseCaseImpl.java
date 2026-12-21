package um.tesoreria.core.hexagonal.compras.proveedor.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorDatosFacturaPendiente;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedoresDatosFacturaPendienteUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.out.ProveedorRepository;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetProveedoresDatosFacturaPendienteUseCaseImpl implements GetProveedoresDatosFacturaPendienteUseCase {

    private final ProveedorRepository repository;

    @Override
    public List<ProveedorDatosFacturaPendiente> getDatosByProveedorIds(Collection<Integer> proveedorIds) {
        if (proveedorIds == null || proveedorIds.isEmpty()) {
            return List.of();
        }
        return repository.findDatosFacturaPendienteByProveedorIdIn(proveedorIds);
    }

}
