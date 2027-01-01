package um.tesoreria.core.hexagonal.chequera.producto.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.producto.domain.model.ProductoTipoChequera;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.out.ProductoTipoChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.producto.infrastructure.persistence.mapper.ProductoTipoChequeraMapper;
import um.tesoreria.core.hexagonal.chequera.producto.infrastructure.persistence.repository.JpaProductoTipoChequeraRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaProductoTipoChequeraRepositoryAdapter implements ProductoTipoChequeraRepository {

    private final JpaProductoTipoChequeraRepository repository;
    private final ProductoTipoChequeraMapper mapper;

    @Override
    public List<ProductoTipoChequera> findAllByFacultadIdAndLectivoIdAndTipochequeraId(
            Integer facultadId, Integer lectivoId, Integer tipochequeraId) {
        return repository.findAllByFacultadIdAndLectivoIdAndTipochequeraId(
                facultadId, lectivoId, tipochequeraId).stream().map(mapper::toDomainModel).toList();
    }

}
