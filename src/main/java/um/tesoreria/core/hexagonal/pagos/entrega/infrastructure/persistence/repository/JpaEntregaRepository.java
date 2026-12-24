package um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.entity.EntregaEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaEntregaRepository extends JpaRepository<EntregaEntity, Long> {

    Optional<EntregaEntity> findByEntregaId(Long entregaId);

    List<EntregaEntity> findAllByEntregaIdIn(List<Long> entregaIds);

    List<EntregaEntity> findAllByEntregaIdInOrderByFechaContableAscOrdenContableAsc(List<Long> entregaIds);

    List<EntregaEntity> findAllByEntregaIdInAndAnuladaOrderByFechaContableAscOrdenContableAsc(
            List<Long> entregaIds, Byte anulada);

    Optional<EntregaEntity> findFirstByFechaContableOrderByOrdenContableDesc(OffsetDateTime fechaContable);

    void deleteByEntregaId(Long entregaId);
}
