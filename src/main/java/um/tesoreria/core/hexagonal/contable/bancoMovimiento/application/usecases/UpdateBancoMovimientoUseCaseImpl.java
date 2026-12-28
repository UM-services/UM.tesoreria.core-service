package um.tesoreria.core.hexagonal.contable.bancoMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.application.exception.BancoMovimientoException;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.model.BancoMovimiento;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.CreateBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.UpdateBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.out.BancoMovimientoRepository;

@Component
@RequiredArgsConstructor
public class UpdateBancoMovimientoUseCaseImpl implements UpdateBancoMovimientoUseCase {

    private final BancoMovimientoRepository bancoMovimientoRepository;

    @Override
    public BancoMovimiento updateBancoMovimiento(Long bancoMovimientoId,
                                                 CreateBancoMovimientoUseCase.BancoMovimientoRequest bancoMovimiento) {
        return updateBancoMovimiento(bancoMovimientoId, new BancoMovimiento(
                bancoMovimientoId,
                bancoMovimiento.bancariaId(),
                bancoMovimiento.fecha(),
                bancoMovimiento.orden(),
                bancoMovimiento.tipo(),
                bancoMovimiento.numeroComprobante(),
                bancoMovimiento.concepto(),
                bancoMovimiento.importe(),
                bancoMovimiento.numeroCuenta(),
                bancoMovimiento.debita(),
                bancoMovimiento.fechaConciliacion(),
                bancoMovimiento.anulado(),
                bancoMovimiento.fechaContable(),
                bancoMovimiento.ordenContable(),
                bancoMovimiento.valorMovimientoId()));
    }

    @Override
    public BancoMovimiento updateBancoMovimiento(Long bancoMovimientoId, BancoMovimiento bancoMovimiento) {
        bancoMovimientoRepository.findByBancoMovimientoId(bancoMovimientoId)
                .orElseThrow(() -> new BancoMovimientoException(bancoMovimientoId));
        BancoMovimiento actualizado = new BancoMovimiento(
                bancoMovimientoId,
                bancoMovimiento.bancariaId(),
                bancoMovimiento.fecha(),
                bancoMovimiento.orden(),
                bancoMovimiento.tipo(),
                bancoMovimiento.numeroComprobante(),
                bancoMovimiento.concepto(),
                bancoMovimiento.importe(),
                bancoMovimiento.numeroCuenta(),
                bancoMovimiento.debita(),
                bancoMovimiento.fechaConciliacion(),
                bancoMovimiento.anulado(),
                bancoMovimiento.fechaContable(),
                bancoMovimiento.ordenContable(),
                bancoMovimiento.valorMovimientoId());
        return bancoMovimientoRepository.save(actualizado);
    }
}
