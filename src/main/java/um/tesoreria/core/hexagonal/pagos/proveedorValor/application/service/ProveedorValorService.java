package um.tesoreria.core.hexagonal.pagos.proveedorValor.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.application.exception.ProveedorValorException;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.CreateProveedorValorUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.DeleteProveedorValorUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetLastProveedorValorByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValorByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValorByValorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValorIdsByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByValorMovimientoIdUseCase;

import java.util.List;

@Service("pagosProveedorValorService")
@RequiredArgsConstructor
public class ProveedorValorService {

    private final CreateProveedorValorUseCase createProveedorValorUseCase;
    private final GetProveedorValoresByProveedorMovimientoIdUseCase getProveedorValoresByProveedorMovimientoIdUseCase;
    private final GetProveedorValoresByValorMovimientoIdUseCase getProveedorValoresByValorMovimientoIdUseCase;
    private final GetProveedorValorByValorMovimientoIdUseCase getProveedorValorByValorMovimientoIdUseCase;
    private final GetProveedorValorByIdUseCase getProveedorValorByIdUseCase;
    private final GetLastProveedorValorByProveedorMovimientoIdUseCase getLastProveedorValorByProveedorMovimientoIdUseCase;
    private final GetProveedorValorIdsByProveedorMovimientoIdUseCase getProveedorValorIdsByProveedorMovimientoIdUseCase;
    private final DeleteProveedorValorUseCase deleteProveedorValorUseCase;

    public ProveedorValor create(ProveedorValor proveedorValor) {
        return createProveedorValorUseCase.createProveedorValor(proveedorValor);
    }

    public List<ProveedorValor> findAllByProveedorMovimientoId(Long proveedorMovimientoId) {
        return getProveedorValoresByProveedorMovimientoIdUseCase.getProveedorValores(proveedorMovimientoId);
    }

    public List<ProveedorValor> findAllByValorMovimientoId(Long valorMovimientoId) {
        return getProveedorValoresByValorMovimientoIdUseCase
                .getProveedorValoresByValorMovimientoId(valorMovimientoId);
    }

    public ProveedorValor findByValorMovimientoId(Long valorMovimientoId) {
        return getProveedorValorByValorMovimientoIdUseCase
                .getProveedorValorByValorMovimientoId(valorMovimientoId)
                .orElseThrow(() -> new ProveedorValorException(valorMovimientoId));
    }

    public ProveedorValor findByProveedorValorId(Long proveedorValorId) {
        return getProveedorValorByIdUseCase.getProveedorValorById(proveedorValorId)
                .orElseThrow(ProveedorValorException::new);
    }

    public ProveedorValor findLastByProveedorMovimientoId(Long proveedorMovimientoId) {
        return getLastProveedorValorByProveedorMovimientoIdUseCase
                .getLastProveedorValorByProveedorMovimientoId(proveedorMovimientoId)
                .orElseThrow(() -> new ProveedorValorException(proveedorMovimientoId));
    }

    public List<Long> findAllIdsByProveedorMovimientoId(Long proveedorMovimientoId) {
        return getProveedorValorIdsByProveedorMovimientoIdUseCase.getProveedorValorIds(proveedorMovimientoId);
    }

    public ProveedorValor add(ProveedorValor proveedorValor) {
        return createProveedorValorUseCase.createProveedorValor(proveedorValor);
    }

    public void deleteByProveedorValorId(Long proveedorValorId) {
        deleteProveedorValorUseCase.deleteByProveedorValorId(proveedorValorId);
    }

    public void deleteAllByProveedorValorIdIn(List<Long> proveedorValorIds) {
        deleteProveedorValorUseCase.deleteAllByProveedorValorIdIn(proveedorValorIds);
    }
}
