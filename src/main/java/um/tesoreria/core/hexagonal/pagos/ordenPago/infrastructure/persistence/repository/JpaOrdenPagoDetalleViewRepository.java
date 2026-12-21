package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity.OrdenPagoDetalleViewEntity;

@Repository
public interface JpaOrdenPagoDetalleViewRepository extends JpaRepository<OrdenPagoDetalleViewEntity, String>,
        OrdenPagoDetalleViewRepositoryCustom {

}
