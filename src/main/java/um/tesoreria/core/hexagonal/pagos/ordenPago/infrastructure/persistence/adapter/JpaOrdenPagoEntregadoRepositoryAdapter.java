package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoEntregado;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoEntregadoRepository;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.mapper.OrdenPagoEntregadoMapper;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.repository.JpaOrdenPagoEntregadoRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaOrdenPagoEntregadoRepositoryAdapter implements OrdenPagoEntregadoRepository {

    private final JpaOrdenPagoEntregadoRepository jpaRepository;
    private final OrdenPagoEntregadoMapper mapper;

    @Override
    public Optional<OrdenPagoEntregado> findByOrdenPagoId(Long ordenPagoId) {
        return jpaRepository.findByOrdenPagoId(ordenPagoId).map(mapper::toDomain);
    }
}
