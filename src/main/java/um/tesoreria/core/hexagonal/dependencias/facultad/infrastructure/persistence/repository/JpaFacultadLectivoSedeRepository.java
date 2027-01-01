package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.entity.FacultadLectivoSedeEntity;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.entity.FacultadLectivoSedePk;

import java.util.List;

@Repository
public interface JpaFacultadLectivoSedeRepository
        extends JpaRepository<FacultadLectivoSedeEntity, FacultadLectivoSedePk> {

    List<FacultadLectivoSedeEntity> findAllByLectivoId(Integer lectivoId);

    List<FacultadLectivoSedeEntity> findAllByLectivoIdAndGeograficaId(Integer lectivoId, Integer geograficaId);
}
