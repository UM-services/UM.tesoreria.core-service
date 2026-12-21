package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.exception.ProveedorArticuloException;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.UpdateProveedorArticuloUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out.ProveedorArticuloRepository;

@Component
@RequiredArgsConstructor
public class UpdateProveedorArticuloUseCaseImpl implements UpdateProveedorArticuloUseCase {

    private final ProveedorArticuloRepository proveedorArticuloRepository;

    @Override
    @Transactional
    public ProveedorArticulo update(Long proveedorArticuloId, ProveedorArticulo cambios) {
        ProveedorArticulo actual = proveedorArticuloRepository.findById(proveedorArticuloId)
                .orElseThrow(() -> new ProveedorArticuloException(proveedorArticuloId));
        ProveedorArticulo actualizado = new ProveedorArticulo(
                proveedorArticuloId,
                cambios.proveedorMovimientoId() != null ? cambios.proveedorMovimientoId() : actual.proveedorMovimientoId(),
                cambios.orden() != null ? cambios.orden() : actual.orden(),
                cambios.articuloId() != null ? cambios.articuloId() : actual.articuloId(),
                cambios.cantidad() != null ? cambios.cantidad() : actual.cantidad(),
                cambios.concepto() != null ? cambios.concepto() : actual.concepto(),
                cambios.precioUnitario() != null ? cambios.precioUnitario() : actual.precioUnitario(),
                cambios.precioFinal() != null ? cambios.precioFinal() : actual.precioFinal(),
                cambios.entregado() != null ? cambios.entregado() : actual.entregado(),
                cambios.asignado() != null ? cambios.asignado() : actual.asignado());
        return proveedorArticuloRepository.save(actualizado);
    }
}
