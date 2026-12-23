package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity.OrdenPagoConsultaEntity;

import java.util.Optional;

public interface JpaOrdenPagoConsultaRepository
        extends JpaRepository<OrdenPagoConsultaEntity, Long>, JpaOrdenPagoConsultaRepositoryCustom {

    Optional<OrdenPagoConsultaEntity> findByProveedorMovimientoIdAndComprobanteId(Long proveedorMovimientoId,
                                                                                Integer comprobanteId);
}
