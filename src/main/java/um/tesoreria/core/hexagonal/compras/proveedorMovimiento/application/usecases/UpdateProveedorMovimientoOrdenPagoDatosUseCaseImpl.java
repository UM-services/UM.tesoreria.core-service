package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.UpdateProveedorMovimientoOrdenPagoDatosUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UpdateProveedorMovimientoOrdenPagoDatosUseCaseImpl
        implements UpdateProveedorMovimientoOrdenPagoDatosUseCase {

    private final ProveedorMovimientoRepository repository;

    @Override
    @Transactional
    public Optional<ProveedorMovimientoOrdenPago> updateDatos(Long proveedorMovimientoId,
                                                              String nombreBeneficiario,
                                                              String concepto) {
        return repository.updateOrdenPagoDatos(proveedorMovimientoId, nombreBeneficiario, concepto);
    }
}
