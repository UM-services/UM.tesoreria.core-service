package um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.application.exception.IngresoAsientoException;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.IngresoAsiento;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.IngresoAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.IngresoAsientoRepository;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class IngresoAsientoService implements IngresoAsientoUseCase {

    private final IngresoAsientoRepository repository;

    @Override
    public IngresoAsiento findByUnique(OffsetDateTime fechaContable, Integer tipoPagoId) {
        return repository.findByFechaContableAndTipoPagoId(fechaContable, tipoPagoId)
                .orElseThrow(() -> new IngresoAsientoException(fechaContable, tipoPagoId));
    }

}
