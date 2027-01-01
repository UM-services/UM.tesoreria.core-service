package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraPreunivEntity;

import java.util.List;

@Repository
public interface JpaChequeraPreunivRepository extends JpaRepository<ChequeraPreunivEntity, Long> {
    List<ChequeraPreunivEntity> findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonaKeyIn(
            Integer facultadId, Integer lectivoId, Integer geograficaId, List<String> personaKeys);
    List<ChequeraPreunivEntity> findAllByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId);
}
