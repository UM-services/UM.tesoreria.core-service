package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioEventoEntity;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface JpaEnvioEventoRepository extends JpaRepository<EnvioEventoEntity, UUID> {

    /** Bitácora de la auditoría: todos los intentos de las chequeras del documento. */
    List<EnvioEventoEntity> findAllByChequeraIdInOrderByCreatedAsc(Collection<Long> chequeraIds);

}
