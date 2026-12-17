package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.entity.EnvioFacturacionEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaEnvioFacturacionRepository extends JpaRepository<EnvioFacturacionEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EnvioFacturacionEntity> findWithLockByFacturacionElectronicaId(Long facturacionElectronicaId);

    List<EnvioFacturacionEntity> findAllByFacturacionElectronicaIdIn(List<Long> facturacionElectronicaIds);

    long countByEstado(EstadoEnvioFacturacion estado);

    long countByPrioridadGreaterThan(int prioridad);

    Optional<EnvioFacturacionEntity> findFirstByEstadoInOrderByFacturacionElectronicaIdAsc(
            List<EstadoEnvioFacturacion> estados);

    Optional<EnvioFacturacionEntity> findFirstByEstadoInAndProximoIntentoIsNotNullOrderByProximoIntentoAsc(
            List<EstadoEnvioFacturacion> estados);

    Optional<EnvioFacturacionEntity> findFirstByEstadoOrderByEnviadoAtDesc(EstadoEnvioFacturacion estado);

    List<EnvioFacturacionEntity> findTop10ByEstadoInOrderByUpdatedDesc(List<EstadoEnvioFacturacion> estados);
}
