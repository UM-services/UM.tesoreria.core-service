package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.entity.PoliticaArancelariaDetalleEntity;

import java.util.List;

@Repository
public interface JpaPoliticaArancelariaDetalleRepository
        extends JpaRepository<PoliticaArancelariaDetalleEntity, Long> {

    List<PoliticaArancelariaDetalleEntity> findAllByJobIdOrderByDetalleIdAsc(Long jobId);

    List<PoliticaArancelariaDetalleEntity> findAllByJobIdAndEstadoAndDetalleIdGreaterThanOrderByDetalleIdAsc(
            Long jobId, PoliticaArancelariaTareaEstado estado, Long afterDetalleId, Pageable pageable);

    List<PoliticaArancelariaDetalleEntity> findAllByJobIdAndDetalleIdGreaterThanOrderByDetalleIdAsc(
            Long jobId, Long afterDetalleId, Pageable pageable);
}
