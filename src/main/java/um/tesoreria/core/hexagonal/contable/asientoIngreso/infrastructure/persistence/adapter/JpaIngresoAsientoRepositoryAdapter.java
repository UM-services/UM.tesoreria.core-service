package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.IngresoAsiento;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.IngresoAsientoRepository;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.mapper.IngresoAsientoMapper;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.repository.JpaIngresoAsientoRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaIngresoAsientoRepositoryAdapter implements IngresoAsientoRepository {

    private final JpaIngresoAsientoRepository jpaRepository;
    private final IngresoAsientoMapper mapper;

    @Override
    public Optional<IngresoAsiento> findByFechaContableAndTipoPagoId(OffsetDateTime fechaContable,
                                                                     Integer tipoPagoId) {
        return jpaRepository.findByFechaContableAndTipoPagoId(fechaContable, tipoPagoId).map(mapper::toDomain);
    }


    @Override
    public Optional<Integer> findMaxOrdenContableByFecha(OffsetDateTime fechaContable) {
        return jpaRepository.findFirstByFechaContableOrderByOrdenContableDesc(fechaContable)
                .map(entity -> entity.getOrdenContable());
    }
}