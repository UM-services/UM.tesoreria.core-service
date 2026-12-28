package um.tesoreria.core.hexagonal.chequera.producto.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.producto.infrastructure.persistence.entity.ProductoTipoChequeraEntity;

import java.util.List;

@Repository
public interface JpaProductoTipoChequeraRepository
        extends JpaRepository<ProductoTipoChequeraEntity, Long> {

    List<ProductoTipoChequeraEntity> findAllByFacultadIdAndLectivoIdAndTipochequeraId(
            Integer facultadId, Integer lectivoId, Integer tipochequeraId);

}
