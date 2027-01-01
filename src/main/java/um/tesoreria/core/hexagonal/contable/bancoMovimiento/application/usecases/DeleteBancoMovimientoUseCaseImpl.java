package um.tesoreria.core.hexagonal.contable.bancoMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.DeleteBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.out.BancoMovimientoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DeleteBancoMovimientoUseCaseImpl implements DeleteBancoMovimientoUseCase {

    private final BancoMovimientoRepository bancoMovimientoRepository;

    @Override
    public void deleteByBancoMovimientoId(Long bancoMovimientoId) {
        bancoMovimientoRepository.deleteByBancoMovimientoId(bancoMovimientoId);
    }

    @Override
    public void deleteAllByBancoMovimientoIdIn(List<Long> bancoMovimientoIds) {
        bancoMovimientoRepository.deleteAllByBancoMovimientoIdIn(bancoMovimientoIds);
    }
}
