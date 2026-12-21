package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.exception.ValorMovimientoException;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.CreateValorMovimientoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.UpdateValorMovimientoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;

@Component
@RequiredArgsConstructor
public class UpdateValorMovimientoUseCaseImpl implements UpdateValorMovimientoUseCase {

    private final ValorMovimientoRepository valorMovimientoRepository;

    @Override
    public ValorMovimiento updateValorMovimiento(Long valorMovimientoId,
                                                 CreateValorMovimientoUseCase.ValorMovimientoRequest nuevo) {
        return updateValorMovimiento(valorMovimientoId, new ValorMovimiento(
                valorMovimientoId,
                nuevo.valorId(),
                nuevo.fechaEmision(),
                nuevo.numero(),
                nuevo.bancariaIdOrigen(),
                nuevo.fechaEfectivizacion(),
                nuevo.importe(),
                nuevo.estado(),
                nuevo.nombreTitular(),
                nuevo.cuitTitular(),
                nuevo.reemplazo(),
                nuevo.fechaContable(),
                nuevo.ordenContable(),
                nuevo.letras(),
                nuevo.fechaContableAnulacion(),
                nuevo.ordenContableAnulacion()));
    }

    @Override
    public ValorMovimiento updateValorMovimiento(Long valorMovimientoId, ValorMovimiento nuevo) {
        valorMovimientoRepository.findById(valorMovimientoId)
                .orElseThrow(() -> new ValorMovimientoException(valorMovimientoId));
        ValorMovimiento actualizado = new ValorMovimiento(
                valorMovimientoId,
                nuevo.valorId(),
                nuevo.fechaEmision(),
                nuevo.numero(),
                nuevo.bancariaIdOrigen(),
                nuevo.fechaEfectivizacion(),
                nuevo.importe(),
                nuevo.estado(),
                nuevo.nombreTitular(),
                nuevo.cuitTitular(),
                nuevo.reemplazo(),
                nuevo.fechaContable(),
                nuevo.ordenContable(),
                nuevo.letras(),
                nuevo.fechaContableAnulacion(),
                nuevo.ordenContableAnulacion());
        return valorMovimientoRepository.save(actualizado);
    }
}
