package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.persistence.entity.FacultadPagoCuentaEntity;

import java.util.Optional;

@Repository
public interface JpaFacultadPagoCuentaRepository extends JpaRepository<FacultadPagoCuentaEntity, Long> {

    Optional<FacultadPagoCuentaEntity> findByFacultadIdAndTipoPagoId(Integer facultadId, Integer tipoPagoId);
}
