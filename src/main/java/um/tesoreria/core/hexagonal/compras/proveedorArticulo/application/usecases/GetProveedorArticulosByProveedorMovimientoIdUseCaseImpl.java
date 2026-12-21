package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorArticulosByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out.ProveedorArticuloRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetProveedorArticulosByProveedorMovimientoIdUseCaseImpl
        implements GetProveedorArticulosByProveedorMovimientoIdUseCase {

    private static final BigDecimal CERO = BigDecimal.ZERO;

    private final ProveedorArticuloRepository proveedorArticuloRepository;

    @Override
    public List<ProveedorArticulo> getProveedorArticulos(Long proveedorMovimientoId) {
        return proveedorArticuloRepository.findAllByProveedorMovimientoId(proveedorMovimientoId);
    }

    @Override
    public List<ProveedorArticulo> getProveedorArticulos(List<Long> proveedorMovimientoIds) {
        return proveedorArticuloRepository.findAllByProveedorMovimientoIdIn(proveedorMovimientoIds);
    }

    @Override
    public List<ProveedorArticulo> getProveedorArticulosByProveedorMovimientoId(Long proveedorMovimientoId,
                                                                                Boolean asignables) {
        if (Boolean.TRUE.equals(asignables)) {
            return proveedorArticuloRepository.findAllByProveedorMovimientoIdAndEntregadoOrderByOrden(
                    proveedorMovimientoId, CERO);
        }
        return proveedorArticuloRepository.findAllByProveedorMovimientoIdOrderByOrden(proveedorMovimientoId);
    }

    @Override
    public List<ProveedorArticulo> getProveedorArticulosByProveedorMovimientoIds(List<Long> proveedorMovimientoIds,
                                                                                 Boolean asignables) {
        if (proveedorMovimientoIds == null || proveedorMovimientoIds.isEmpty()) {
            return List.of();
        }
        if (Boolean.TRUE.equals(asignables)) {
            return proveedorArticuloRepository.findAllByProveedorMovimientoIdInAndEntregadoOrderByOrden(
                    proveedorMovimientoIds, CERO);
        }
        return proveedorArticuloRepository.findAllByProveedorMovimientoIdInOrderByOrden(proveedorMovimientoIds);
    }
}
