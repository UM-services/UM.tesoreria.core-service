package um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.model.BancoMovimiento;

public interface UpdateBancoMovimientoUseCase {

    BancoMovimiento updateBancoMovimiento(Long bancoMovimientoId, BancoMovimiento bancoMovimiento);

    BancoMovimiento updateBancoMovimiento(Long bancoMovimientoId,
                                          CreateBancoMovimientoUseCase.BancoMovimientoRequest bancoMovimiento);
}
