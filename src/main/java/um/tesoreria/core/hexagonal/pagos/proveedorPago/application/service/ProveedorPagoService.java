package um.tesoreria.core.hexagonal.pagos.proveedorPago.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.CreateProveedorPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.DeleteProveedorPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByIdsUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdFacturaUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.UpdateProveedorPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdPagoUseCase;

import java.util.List;

@Service("pagosProveedorPagoService")
@RequiredArgsConstructor
public class ProveedorPagoService {

    private final CreateProveedorPagoUseCase createProveedorPagoUseCase;
    private final GetProveedorPagosByProveedorMovimientoIdPagoUseCase getProveedorPagosByProveedorMovimientoIdPagoUseCase;
    private final GetProveedorPagosByProveedorMovimientoIdFacturaUseCase getProveedorPagosByProveedorMovimientoIdFacturaUseCase;
    private final GetProveedorPagosByIdsUseCase getProveedorPagosByIdsUseCase;
    private final UpdateProveedorPagoUseCase updateProveedorPagoUseCase;
    private final DeleteProveedorPagoUseCase deleteProveedorPagoUseCase;

    public ProveedorPago create(ProveedorPago proveedorPago) {
        return createProveedorPagoUseCase.createProveedorPago(proveedorPago);
    }

    public List<ProveedorPago> findAllByProveedorMovimientoIdPago(Long proveedorMovimientoIdPago) {
        return getProveedorPagosByProveedorMovimientoIdPagoUseCase.getProveedorPagos(proveedorMovimientoIdPago);
    }

    public List<ProveedorPago> findAllByProveedorMovimientoIdFactura(Long proveedorMovimientoIdFactura) {
        return getProveedorPagosByProveedorMovimientoIdFacturaUseCase
                .getProveedorPagosByFactura(proveedorMovimientoIdFactura);
    }

    public List<ProveedorPago> findAllByIds(List<Long> proveedorPagoIds) {
        return getProveedorPagosByIdsUseCase.getProveedorPagosByIds(proveedorPagoIds);
    }

    public ProveedorPago update(Long proveedorPagoId, ProveedorPago proveedorPago) {
        return updateProveedorPagoUseCase.updateProveedorPago(proveedorPagoId, proveedorPago);
    }

    public void deleteByProveedorPagoId(Long proveedorPagoId) {
        deleteProveedorPagoUseCase.deleteByProveedorPagoId(proveedorPagoId);
    }

    public void deleteAllByProveedorPagoIdIn(List<Long> proveedorPagoIds) {
        deleteProveedorPagoUseCase.deleteAllByProveedorPagoIdIn(proveedorPagoIds);
    }

    public boolean existsTrazaContableByFactura(Long proveedorMovimientoIdFactura) {
        return !findAllByProveedorMovimientoIdFactura(proveedorMovimientoIdFactura).isEmpty();
    }
}
