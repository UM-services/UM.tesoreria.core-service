package um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.model.TipoPago;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.ports.out.TipoPagoRepository;
import um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.persistence.mapper.TipoPagoMapper;
import um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.persistence.repository.JpaTipoPagoRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaTipoPagoRepositoryAdapter implements TipoPagoRepository {

    private final JpaTipoPagoRepository jpaRepository;
    private final TipoPagoMapper mapper;

    @Override
    public List<TipoPago> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
    }
}
