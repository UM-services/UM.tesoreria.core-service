package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.GetClavesMovimientoContableUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out.CuentaMovimientoRepository;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class GetClavesMovimientoContableUseCaseImpl implements GetClavesMovimientoContableUseCase {

    private final CuentaMovimientoRepository repository;

    @Override
    public Map<OffsetDateTime, Set<Integer>> getClavesDesde(OffsetDateTime fechaContableDesde) {
        Map<OffsetDateTime, Set<Integer>> claves = new HashMap<>();
        repository.findClavesDesde(fechaContableDesde)
                .forEach(clave -> claves.computeIfAbsent(clave.fechaContable(), k -> new HashSet<>())
                        .add(clave.ordenContable()));
        return claves;
    }

}
