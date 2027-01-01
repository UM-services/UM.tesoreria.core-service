package um.tesoreria.core.hexagonal.pagos.entrega.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.Entrega;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaDetalle;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.EntregaComandoUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out.EntregaDetalleRepository;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out.EntregaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class EntregaComandoUseCaseImpl implements EntregaComandoUseCase {

    private final EntregaRepository entregaRepository;
    private final EntregaDetalleRepository entregaDetalleRepository;

    @Override
    @Transactional
    public Long createEntrega(OffsetDateTime fecha, Integer ubicacionId, OffsetDateTime fechaContable,
                              Integer ordenContable, String tipo, Long trackId) {
        Entrega entrega = entregaRepository.save(Entrega.builder()
                .fecha(fecha)
                .ubicacionId(ubicacionId)
                .fechaContable(fechaContable)
                .ordenContable(ordenContable)
                .tipo(tipo)
                .trackId(trackId)
                .build());
        return entrega.entregaId();
    }

    @Override
    public void deleteEntrega(Long entregaId) {
        entregaRepository.deleteByEntregaId(entregaId);
    }

    @Override
    @Transactional
    public Long createEntregaDetalle(Long entregaId, Long articuloId, Long proveedorMovimientoId, Integer orden,
                                     String concepto, BigDecimal cantidad, Long trackId) {
        EntregaDetalle detalle = entregaDetalleRepository.save(EntregaDetalle.builder()
                .entregaId(entregaId)
                .articuloId(articuloId)
                .proveedorMovimientoId(proveedorMovimientoId)
                .orden(orden)
                .concepto(concepto)
                .cantidad(cantidad)
                .trackId(trackId)
                .build());
        return detalle.entregaDetalleId();
    }

    @Override
    public void deleteEntregaDetalle(Long entregaDetalleId) {
        entregaDetalleRepository.deleteByEntregaDetalleId(entregaDetalleId);
    }
}
