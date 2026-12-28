package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.entity.FacultadPersonaEntity;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface JpaFacultadPersonaRepository extends JpaRepository<FacultadPersonaEntity, Long> {

    List<FacultadPersonaEntity> findAllByPersonaIdAndDocumentoIdAndLectivoId(BigDecimal personaId, Integer documentoId,
                                                                             Integer lectivoId);
}
