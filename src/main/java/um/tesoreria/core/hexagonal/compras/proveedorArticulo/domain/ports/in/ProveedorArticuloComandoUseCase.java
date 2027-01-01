package um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in;

import java.math.BigDecimal;
import java.util.List;

public interface ProveedorArticuloComandoUseCase {

    void updateAsignadoYEntregado(Long proveedorArticuloId, BigDecimal asignado, BigDecimal entregado);

    void createProveedorArticuloTrack(Long proveedorMovimientoId, Long proveedorArticuloId, Long trackId,
                                      BigDecimal importe);

    void deleteProveedorArticuloTracksByProveedorArticuloIdIn(List<Long> proveedorArticuloIds);

    void deleteProveedorArticuloTrackByProveedorArticuloIdAndTrackId(Long proveedorArticuloId, Long trackId);
}
