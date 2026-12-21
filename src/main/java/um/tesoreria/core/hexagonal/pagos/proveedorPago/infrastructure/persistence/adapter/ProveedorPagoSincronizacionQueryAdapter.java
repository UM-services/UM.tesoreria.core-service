package um.tesoreria.core.hexagonal.pagos.proveedorPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPagoDesincronizado;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out.ProveedorPagoSincronizacionQueryPort;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.infrastructure.persistence.repository.JpaProveedorPagoRepository;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class ProveedorPagoSincronizacionQueryAdapter implements ProveedorPagoSincronizacionQueryPort {

    private final JpaProveedorPagoRepository jpaProveedorPagoRepository;
    private final GetProveedorValoresByProveedorMovimientoIdUseCase getProveedorValoresUseCase;
    private final GetValorMovimientosByIdInUseCase getValorMovimientosByIdInUseCase;

    @Override
    public List<ProveedorPagoDesincronizado> findDesincronizados() {
        var pagos = new ArrayList<>(
                jpaProveedorPagoRepository.findAll().stream()
                        .filter(pago -> pago.getProveedorMovimientoIdPago() != null
                                && pago.getProveedorPagoId() != null)
                        .sorted(Comparator.comparing(pago -> pago.getProveedorPagoId()))
                        .toList());
        List<ProveedorPagoDesincronizado> resultado = new ArrayList<>();
        for (var pago : pagos) {
            var valores = getProveedorValoresUseCase
                    .getProveedorValores(pago.getProveedorMovimientoIdPago());
            if (valores == null || valores.isEmpty()) {
                continue;
            }
            Integer mejorOrden = null;
            Long valorMovimientoId = null;
            for (var valor : valores) {
                if (valor.valorMovimientoId() == null) {
                    continue;
                }
                if (mejorOrden == null || valor.orden() < mejorOrden) {
                    mejorOrden = valor.orden();
                    valorMovimientoId = valor.valorMovimientoId();
                }
            }
            if (valorMovimientoId == null) {
                continue;
            }
            Map<Long, OffsetDateTime> fechas = new HashMap<>();
            for (var detalle : getValorMovimientosByIdInUseCase
                    .getValorMovimientos(List.of(valorMovimientoId))) {
                fechas.put(detalle.valorMovimientoId(), detalle.fechaEmision());
            }
            OffsetDateTime fechaEmision = fechas.get(valorMovimientoId);
            if (fechaEmision == null || Objects.equals(pago.getFechaPago(), fechaEmision)) {
                continue;
            }
            resultado.add(new ProveedorPagoDesincronizado(pago.getProveedorPagoId(), fechaEmision));
        }
        return resultado;
    }
}
