package um.tesoreria.core.hexagonal.chequera.alcance.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.alcance.infrastructure.persistence.entity.AlcanceLockEntity;

import java.util.Optional;

@Repository
public interface JpaAlcanceLockRepository extends JpaRepository<AlcanceLockEntity, Long> {

    Optional<AlcanceLockEntity> findFirstByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId,
                                                                                Integer facultadId,
                                                                                Integer geograficaId);

    void deleteByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId, Integer facultadId,
                                                       Integer geograficaId);
}
