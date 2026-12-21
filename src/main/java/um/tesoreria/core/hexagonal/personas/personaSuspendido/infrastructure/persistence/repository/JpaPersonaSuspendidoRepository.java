package um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.persistence.entity.PersonaSuspendidoEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaPersonaSuspendidoRepository extends JpaRepository<PersonaSuspendidoEntity, Long> {

    List<PersonaSuspendidoEntity> findAllByFacultadIdAndGeograficaId(Integer facultadId, Integer geograficaId);

    Optional<PersonaSuspendidoEntity> findByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId);

    Optional<PersonaSuspendidoEntity> findByPersonaSuspendidoId(Long personaSuspendidoId);

    void deleteByPersonaSuspendidoId(Long personaSuspendidoId);

}
