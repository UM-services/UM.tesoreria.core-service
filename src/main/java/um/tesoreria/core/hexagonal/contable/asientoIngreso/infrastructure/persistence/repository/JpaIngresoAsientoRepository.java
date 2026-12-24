package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.entity.IngresoAsientoEntity;

import java.time.OffsetDateTime;
import java.util.Optional;

@Repository
public interface JpaIngresoAsientoRepository extends JpaRepository<IngresoAsientoEntity, Long> {

    Optional<IngresoAsientoEntity> findByFechaContableAndTipoPagoId(OffsetDateTime fechaContable,
                                                                    Integer tipoPagoId);

    Optional<IngresoAsientoEntity> findFirstByFechaContableOrderByOrdenContableDesc(OffsetDateTime fechaContable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<IngresoAsientoEntity> findFirstByFechaContableAndTipoPagoId(OffsetDateTime fechaContable,
                                                                         Integer tipoPagoId);

    boolean existsByFechaContableAndOrdenContableAndTipoPagoIdNot(OffsetDateTime fechaContable,
                                                                  Integer ordenContable,
                                                                  Integer tipoPagoId);

}
