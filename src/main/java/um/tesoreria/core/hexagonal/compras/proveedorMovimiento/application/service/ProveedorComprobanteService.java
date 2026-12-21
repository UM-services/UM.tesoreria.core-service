package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorComprobante;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorComprobantesByOrdenPagoUseCase;

import java.util.List;

@Service("comprasProveedorComprobanteService")
@RequiredArgsConstructor
public class ProveedorComprobanteService {

    private final GetProveedorComprobantesByOrdenPagoUseCase getProveedorComprobantes;

    public List<ProveedorComprobante> findAllByOrdenPagoId(Long proveedorMovimientoId) {
        return getProveedorComprobantes.getProveedorComprobantes(proveedorMovimientoId);
    }
}
