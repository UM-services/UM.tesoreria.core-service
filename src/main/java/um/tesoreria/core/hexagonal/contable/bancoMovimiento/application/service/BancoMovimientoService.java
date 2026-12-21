package um.tesoreria.core.hexagonal.contable.bancoMovimiento.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.application.exception.BancoMovimientoException;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.model.BancoMovimiento;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.CreateBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.DeleteBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.GetBancoMovimientoByValorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.GetLastBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.UpdateBancoMovimientoUseCase;

import java.time.OffsetDateTime;
import java.util.List;

@Service("contableBancoMovimientoService")
@RequiredArgsConstructor
public class BancoMovimientoService {

    private final CreateBancoMovimientoUseCase createBancoMovimiento;
    private final GetLastBancoMovimientoUseCase getLastBancoMovimiento;
    private final GetBancoMovimientoByValorMovimientoIdUseCase getBancoMovimientoByValorMovimientoId;
    private final UpdateBancoMovimientoUseCase updateBancoMovimiento;
    private final DeleteBancoMovimientoUseCase deleteBancoMovimiento;

    /**
     * Réplica de {@code clsDAOBancoMov.newId}: 1 + el último orden del banco en esa fecha.
     */
    public Long nextOrden(Long bancariaId, OffsetDateTime fecha) {
        return getLastBancoMovimiento.getLastBancoMovimiento(bancariaId, fecha)
                .map(bancoMovimiento -> bancoMovimiento.orden() + 1)
                .orElse(1L);
    }

    public BancoMovimiento create(BancoMovimiento bancoMovimiento) {
        return createBancoMovimiento.createBancoMovimiento(bancoMovimiento);
    }

    public BancoMovimiento add(BancoMovimiento bancoMovimiento) {
        return createBancoMovimiento.createBancoMovimiento(bancoMovimiento);
    }

    public BancoMovimiento findByValorMovimientoId(Long valorMovimientoId) {
        return getBancoMovimientoByValorMovimientoId.getBancoMovimientoByValorMovimientoId(valorMovimientoId)
                .orElseThrow(BancoMovimientoException::new);
    }

    public BancoMovimiento update(BancoMovimiento bancoMovimiento, Long bancoMovimientoId) {
        return updateBancoMovimiento.updateBancoMovimiento(bancoMovimientoId, bancoMovimiento);
    }

    public void deleteByBancoMovimientoId(Long bancoMovimientoId) {
        deleteBancoMovimiento.deleteByBancoMovimientoId(bancoMovimientoId);
    }

    public void deleteAllByBancoMovimientoIdIn(List<Long> bancoMovimientoIds) {
        deleteBancoMovimiento.deleteAllByBancoMovimientoIdIn(bancoMovimientoIds);
    }
}
