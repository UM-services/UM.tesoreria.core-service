package um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out;

import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import java.util.List;
import java.util.Optional;

public interface CarreraRepository {

    List<Carrera> findAll();
    List<Carrera> findAllByFacultadIdOrderByUniqueIdDesc(Integer facultadId);
    Optional<Carrera> findByUniqueId(Long uniqueId);
    Optional<Carrera> findByFacultadIdAndPlanIdAndCarreraId(Integer facultadId, Integer planId, Integer carreraId);
    Carrera save(Carrera carrera);
    List<Carrera> saveAll(List<Carrera> carreras);

}
