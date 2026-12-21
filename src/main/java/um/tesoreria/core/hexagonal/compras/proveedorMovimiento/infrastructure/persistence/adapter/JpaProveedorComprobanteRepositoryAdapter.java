package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorComprobante;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorComprobanteRepository;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.mapper.ProveedorComprobanteMapper;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.repository.JpaProveedorComprobanteRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaProveedorComprobanteRepositoryAdapter implements ProveedorComprobanteRepository {

    private final JpaProveedorComprobanteRepository jpaRepository;
    private final ProveedorComprobanteMapper mapper;

    @Override
    public List<ProveedorComprobante> findAllByProveedorMovimientoIdOrdenPago(Long proveedorMovimientoId) {
        return jpaRepository.findAllByProveedorMovimientoIdOrdenPago(proveedorMovimientoId).stream()
                .map(mapper::toDomain)
                .toList();
    }
}
