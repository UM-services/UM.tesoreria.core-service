package um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in;

import java.util.List;

public interface DeleteBancoMovimientoUseCase {

    void deleteByBancoMovimientoId(Long bancoMovimientoId);

    void deleteAllByBancoMovimientoIdIn(List<Long> bancoMovimientoIds);
}
