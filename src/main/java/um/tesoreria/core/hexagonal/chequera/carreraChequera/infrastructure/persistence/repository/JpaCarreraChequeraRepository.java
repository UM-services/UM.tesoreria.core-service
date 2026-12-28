package um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.persistence.entity.CarreraChequeraEntity;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaCarreraChequeraRepository extends JpaRepository<CarreraChequeraEntity, Long> {

    List<CarreraChequeraEntity> findAllByFacultadIdAndLectivoIdAndGeograficaIdAndClaseChequeraIdAndCurso(Integer facultadId,
            Integer lectivoId, Integer geograficaId, Integer claseChequeraId, Integer curso);

    Optional<CarreraChequeraEntity> findByCarreraChequeraId(Long carreraChequeraId);

    Optional<CarreraChequeraEntity> findByFacultadIdAndLectivoIdAndPlanIdAndCarreraIdAndClaseChequeraIdAndCursoAndGeograficaId(
            Integer facultadId, Integer lectivoId, Integer planId, Integer carreraId, Integer claseChequeraId,
            Integer curso, Integer geograficaId);

}
