package um.tesoreria.core.hexagonal.contable.bancoMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.model.BancoMovimiento;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.GetBancoMovimientoByValorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.out.BancoMovimientoRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetBancoMovimientoByValorMovimientoIdUseCaseImpl
        implements GetBancoMovimientoByValorMovimientoIdUseCase {

    private final BancoMovimientoRepository bancoMovimientoRepository;

    @Override
    public Optional<BancoMovimiento> getBancoMovimientoByValorMovimientoId(Long valorMovimientoId) {
        return bancoMovimientoRepository.findByValorMovimientoId(valorMovimientoId);
    }
}
