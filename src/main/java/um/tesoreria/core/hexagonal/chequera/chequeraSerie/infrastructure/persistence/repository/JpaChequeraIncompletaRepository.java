package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraIncompletaEntity;

import java.util.List;

@Repository
public interface JpaChequeraIncompletaRepository extends JpaRepository<ChequeraIncompletaEntity, Long> {
    List<ChequeraIncompletaEntity> findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraIdIn(
            Integer lectivoId, Integer facultadId, Integer geograficaId, List<Integer> tipoChequeraIds);
}
