package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in;

import java.util.List;

public interface DeleteValorMovimientoUseCase {

    void deleteByValorMovimientoId(Long valorMovimientoId);

    void deleteAllByValorMovimientoIdIn(List<Long> valorMovimientoIds);
}
