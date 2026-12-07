package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.entity.PoliticaArancelariaJobTareaEntity;

import java.util.List;

@Repository
public interface JpaPoliticaArancelariaJobTareaRepository
        extends JpaRepository<PoliticaArancelariaJobTareaEntity, Long> {

    List<PoliticaArancelariaJobTareaEntity> findAllByJobIdOrderByTareaIdAsc(Long jobId);

    List<PoliticaArancelariaJobTareaEntity> findAllByJobIdAndEstadoAndTareaIdGreaterThanOrderByTareaIdAsc(
            Long jobId, PoliticaArancelariaTareaEstado estado, Long afterTareaId, Pageable pageable);

    long countByJobIdAndEstado(Long jobId, PoliticaArancelariaTareaEstado estado);

    long countByJobIdAndEstadoIn(Long jobId, List<PoliticaArancelariaTareaEstado> estados);
}
