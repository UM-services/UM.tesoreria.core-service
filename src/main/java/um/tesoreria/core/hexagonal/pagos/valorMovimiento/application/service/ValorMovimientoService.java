package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.exception.ValorMovimientoException;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.CreateValorMovimientoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.DeleteValorMovimientoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientoByBancoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientoByContableUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientoByNumeroUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.UpdateValorMovimientoAsientoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.UpdateValorMovimientoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Service("pagosValorMovimientoService")
@RequiredArgsConstructor
public class ValorMovimientoService {

    private final CreateValorMovimientoUseCase createValorMovimientoUseCase;
    private final GetValorMovimientoByIdUseCase getValorMovimientoByIdUseCase;
    private final GetValorMovimientosByIdInUseCase getValorMovimientosByIdInUseCase;
    private final UpdateValorMovimientoAsientoUseCase updateValorMovimientoAsientoUseCase;
    private final GetValorMovimientoByNumeroUseCase getValorMovimientoByNumeroUseCase;
    private final GetValorMovimientoByBancoUseCase getValorMovimientoByBancoUseCase;
    private final GetValorMovimientoByContableUseCase getValorMovimientoByContableUseCase;
    private final GetValorMovimientosByOrdenPagoUseCase getValorMovimientosByOrdenPagoUseCase;
    private final UpdateValorMovimientoUseCase updateValorMovimientoUseCase;
    private final DeleteValorMovimientoUseCase deleteValorMovimientoUseCase;
    private final ValorMovimientoRepository valorMovimientoRepository;

    public ValorMovimiento create(ValorMovimiento valorMovimiento) {
        return createValorMovimientoUseCase.createValorMovimiento(valorMovimiento);
    }

    public ValorMovimiento findById(Long valorMovimientoId) {
        return getValorMovimientoByIdUseCase.getValorMovimientoById(valorMovimientoId)
                .orElseThrow(() -> new ValorMovimientoException(valorMovimientoId));
    }

    public List<ValorMovimiento> findAllByIdIn(List<Long> valorMovimientoIds) {
        return getValorMovimientosByIdInUseCase.getValorMovimientos(valorMovimientoIds);
    }

    public List<ValorMovimiento> findAllByValorMovimientoIdIn(List<Long> valorMovimientoIds) {
        return findAllByIdIn(valorMovimientoIds);
    }

    public List<ValorMovimiento> findAllByOrdenPago(Long proveedorMovimientoId) {
        return getValorMovimientosByOrdenPagoUseCase.getValorMovimientosByOrdenPago(proveedorMovimientoId);
    }

    public ValorMovimiento findByValorMovimientoId(Long valorMovimientoId) {
        return findById(valorMovimientoId);
    }

    public ValorMovimiento findByNumero(Integer valorId, Long numero) {
        return getValorMovimientoByNumeroUseCase.getValorMovimientoByNumero(valorId, numero)
                .orElseThrow(() -> new ValorMovimientoException(valorId, numero));
    }

    public ValorMovimiento findByBanco(Integer valorId, Long numero, Long bancariaId) {
        return getValorMovimientoByBancoUseCase.getValorMovimientoByBanco(valorId, numero, bancariaId)
                .orElseThrow(() -> new ValorMovimientoException(valorId, numero, bancariaId));
    }

    public ValorMovimiento findFirstByContable(OffsetDateTime fechaContable, Integer ordenContable) {
        return getValorMovimientoByContableUseCase.getValorMovimientoByContable(fechaContable, ordenContable)
                .orElseThrow(() -> new ValorMovimientoException(fechaContable, ordenContable));
    }

    public boolean existsByBanco(Integer valorId, Long numero, Long bancariaIdOrigen) {
        return valorMovimientoRepository.existsByValorIdAndNumeroAndBancariaIdOrigen(
                valorId, numero, bancariaIdOrigen);
    }

    public ValorMovimiento add(ValorMovimiento valorMovimiento) {
        return createValorMovimientoUseCase.createValorMovimiento(valorMovimiento);
    }

    public ValorMovimiento update(ValorMovimiento valorMovimiento, Long valorMovimientoId) {
        return updateValorMovimientoUseCase.updateValorMovimiento(valorMovimientoId, valorMovimiento);
    }

    public ValorMovimiento updateAsiento(Long valorMovimientoId, OffsetDateTime fechaContable, Integer ordenContable) {
        return updateValorMovimientoAsientoUseCase.updateAsiento(valorMovimientoId, fechaContable, ordenContable);
    }

    public void deleteByValorMovimientoId(Long valorMovimientoId) {
        deleteValorMovimientoUseCase.deleteByValorMovimientoId(valorMovimientoId);
    }

    public void deleteAllByValorMovimientoIdIn(List<Long> valorMovimientoIds) {
        deleteValorMovimientoUseCase.deleteAllByValorMovimientoIdIn(valorMovimientoIds);
    }
}
