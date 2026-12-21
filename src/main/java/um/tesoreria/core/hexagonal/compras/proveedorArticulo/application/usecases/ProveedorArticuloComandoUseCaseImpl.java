package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.exception.ProveedorArticuloException;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticuloTrack;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.ProveedorArticuloComandoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out.ProveedorArticuloRepository;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out.ProveedorArticuloTrackRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProveedorArticuloComandoUseCaseImpl implements ProveedorArticuloComandoUseCase {

    private final ProveedorArticuloRepository proveedorArticuloRepository;
    private final ProveedorArticuloTrackRepository proveedorArticuloTrackRepository;

    @Override
    @Transactional
    public void updateAsignadoYEntregado(Long proveedorArticuloId, BigDecimal asignado, BigDecimal entregado) {
        ProveedorArticulo actual = proveedorArticuloRepository.findById(proveedorArticuloId)
                .orElseThrow(() -> new ProveedorArticuloException(proveedorArticuloId));
        ProveedorArticulo actualizado = ProveedorArticulo.builder()
                .proveedorArticuloId(actual.getProveedorArticuloId())
                .proveedorMovimientoId(actual.getProveedorMovimientoId())
                .orden(actual.getOrden())
                .articuloId(actual.getArticuloId())
                .cantidad(actual.getCantidad())
                .concepto(actual.getConcepto())
                .precioUnitario(actual.getPrecioUnitario())
                .precioFinal(actual.getPrecioFinal())
                .entregado(entregado != null ? entregado : actual.getEntregado())
                .asignado(asignado != null ? asignado : actual.getAsignado())
                .articuloNombre(actual.getArticuloNombre())
                .articuloDirecto(actual.getArticuloDirecto())
                .build();
        proveedorArticuloRepository.save(actualizado);
    }

    @Override
    public void createProveedorArticuloTrack(Long proveedorMovimientoId, Long proveedorArticuloId, Long trackId,
                                             BigDecimal importe) {
        proveedorArticuloTrackRepository.save(ProveedorArticuloTrack.builder()
                .proveedorMovimientoId(proveedorMovimientoId)
                .proveedorArticuloId(proveedorArticuloId)
                .trackId(trackId)
                .importe(importe)
                .build());
    }

    @Override
    public void deleteProveedorArticuloTracksByProveedorArticuloIdIn(List<Long> proveedorArticuloIds) {
        proveedorArticuloTrackRepository.deleteAllByProveedorArticuloIdIn(proveedorArticuloIds);
    }

    @Override
    public void deleteProveedorArticuloTrackByProveedorArticuloIdAndTrackId(Long proveedorArticuloId, Long trackId) {
        proveedorArticuloTrackRepository.deleteAllByProveedorArticuloIdAndTrackId(proveedorArticuloId, trackId);
    }
}
