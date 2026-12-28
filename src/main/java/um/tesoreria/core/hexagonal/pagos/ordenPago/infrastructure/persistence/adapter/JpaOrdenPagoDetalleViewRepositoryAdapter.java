package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDetalleView;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoDetalleViewRepository;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.mapper.OrdenPagoDetalleViewMapper;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.repository.JpaOrdenPagoDetalleViewRepository;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaOrdenPagoDetalleViewRepositoryAdapter implements OrdenPagoDetalleViewRepository {

    private final JpaOrdenPagoDetalleViewRepository jpaRepository;
    private final OrdenPagoDetalleViewMapper mapper;

    @Override
    public List<OrdenPagoDetalleView> findAllByStrings(List<String> conditions) {
        return jpaRepository.findAllByStrings(conditions).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

}
