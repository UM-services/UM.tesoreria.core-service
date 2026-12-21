package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieAltaEntity;

import java.util.List;

@Repository
public interface JpaChequeraSerieAltaRepository extends JpaRepository<ChequeraSerieAltaEntity, Long> {
    List<ChequeraSerieAltaEntity> findAllByLectivoIdAndFacultadIdAndGeograficaId(
            Integer lectivoId, Integer facultadId, Integer geograficaId);
}
