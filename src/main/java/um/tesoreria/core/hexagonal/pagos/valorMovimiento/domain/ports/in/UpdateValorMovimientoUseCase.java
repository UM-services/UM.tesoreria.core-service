package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;

public interface UpdateValorMovimientoUseCase {

    ValorMovimiento updateValorMovimiento(Long valorMovimientoId, ValorMovimiento nuevo);

    ValorMovimiento updateValorMovimiento(Long valorMovimientoId,
                                          CreateValorMovimientoUseCase.ValorMovimientoRequest nuevo);
}
