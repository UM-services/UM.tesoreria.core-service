package um.tesoreria.core.hexagonal.contable.asientoIngreso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.GetMaxOrdenContableAsientoIngresoUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.IngresoAsientoRepository;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class GetMaxOrdenContableAsientoIngresoUseCaseImpl
        implements GetMaxOrdenContableAsientoIngresoUseCase {

    private final IngresoAsientoRepository repository;

    @Override
    public int maxOrdenContable(OffsetDateTime fechaContable) {
        return repository.findMaxOrdenContableByFecha(fechaContable).orElse(0);
    }
}
