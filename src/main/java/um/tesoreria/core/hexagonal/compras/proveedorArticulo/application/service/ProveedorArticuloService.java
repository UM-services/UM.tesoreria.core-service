package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.*;

import java.util.List;

@Service("comprasProveedorArticuloService")
@RequiredArgsConstructor
public class ProveedorArticuloService {

    private final GetProveedorArticulosByProveedorMovimientoIdUseCase getProveedorArticulosUseCase;
    private final GetProveedorArticuloByIdUseCase getProveedorArticuloByIdUseCase;
    private final SaveProveedorArticuloUseCase saveProveedorArticuloUseCase;
    private final UpdateProveedorArticuloUseCase updateProveedorArticuloUseCase;
    private final DeleteProveedorArticuloUseCase deleteProveedorArticuloUseCase;

    public List<ProveedorArticulo> findAllByProveedorMovimientoId(Long proveedorMovimientoId) {
        return getProveedorArticulosUseCase.getProveedorArticulos(proveedorMovimientoId);
    }

    public List<ProveedorArticulo> findAllByProveedorMovimientoIdIn(List<Long> proveedorMovimientoIds) {
        return getProveedorArticulosUseCase.getProveedorArticulos(proveedorMovimientoIds);
    }

    public List<ProveedorArticulo> findAllByProveedorMovimientoIds(List<Long> proveedorMovimientoIds,
                                                                   Boolean asignables) {
        return getProveedorArticulosUseCase.getProveedorArticulosByProveedorMovimientoIds(
                proveedorMovimientoIds, asignables);
    }

    public List<ProveedorArticulo> findAllByProveedorMovimientoId(Long proveedorMovimientoId, Boolean asignables) {
        return getProveedorArticulosUseCase.getProveedorArticulosByProveedorMovimientoId(
                proveedorMovimientoId, asignables);
    }

    public ProveedorArticulo findByProveedorArticuloId(Long proveedorArticuloId) {
        return getProveedorArticuloByIdUseCase.getById(proveedorArticuloId);
    }

    public ProveedorArticulo add(ProveedorArticulo proveedorArticulo) {
        return saveProveedorArticuloUseCase.save(proveedorArticulo);
    }

    public ProveedorArticulo update(ProveedorArticulo newProveedorArticulo, Long proveedorArticuloId) {
        return updateProveedorArticuloUseCase.update(proveedorArticuloId, newProveedorArticulo);
    }

    public void deleteByProveedorArticuloId(Long proveedorArticuloId) {
        deleteProveedorArticuloUseCase.deleteById(proveedorArticuloId);
    }

    public void deleteAllByProveedorArticuloIdIn(List<Long> proveedorArticuloIds) {
        deleteProveedorArticuloUseCase.deleteAllByIdIn(proveedorArticuloIds);
    }

    public void delete(ProveedorArticulo proveedorArticulo) {
        if (proveedorArticulo != null && proveedorArticulo.proveedorArticuloId() != null) {
            deleteProveedorArticuloUseCase.deleteById(proveedorArticulo.proveedorArticuloId());
        }
    }
}
