package um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out.ValorMovimientoOrdenPort;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Cruce con pagos/valorMovimiento por su puerto público, sólo para ordenar por valorId y número. */
@Component
@RequiredArgsConstructor
public class ValorMovimientoOrdenAdapter implements ValorMovimientoOrdenPort {

    private final GetValorMovimientosByIdInUseCase getValorMovimientosByIdIn;

    @Override
    public Map<Long, ValorOrden> findOrdenByValorMovimientoIds(List<Long> valorMovimientoIds) {
        Map<Long, ValorOrden> resultado = new HashMap<>();
        if (valorMovimientoIds == null || valorMovimientoIds.isEmpty()) {
            return resultado;
        }
        for (var valorMovimiento : getValorMovimientosByIdIn.getValorMovimientos(valorMovimientoIds)) {
            if (valorMovimiento.valorMovimientoId() != null) {
                resultado.put(valorMovimiento.valorMovimientoId(),
                        new ValorOrden(valorMovimiento.valorId(), valorMovimiento.numero()));
            }
        }
        return resultado;
    }
}
