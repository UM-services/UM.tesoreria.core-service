package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieAltaFullEntity;

import java.util.List;

@Repository
public interface JpaChequeraSerieAltaFullRepository extends JpaRepository<ChequeraSerieAltaFullEntity, Long> {
    List<ChequeraSerieAltaFullEntity> findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraId(
            Integer lectivoId, Integer facultadId, Integer geograficaId, Integer tipoChequeraId);
}
