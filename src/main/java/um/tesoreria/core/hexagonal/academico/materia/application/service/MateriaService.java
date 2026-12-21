package um.tesoreria.core.hexagonal.academico.materia.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.academico.materia.application.exception.MateriaException;
import um.tesoreria.core.hexagonal.academico.materia.domain.model.Materia;
import um.tesoreria.core.hexagonal.academico.materia.domain.ports.in.GetAllMateriaUseCase;
import um.tesoreria.core.hexagonal.academico.materia.domain.ports.in.GetMateriaByUniqueUseCase;
import um.tesoreria.core.hexagonal.academico.materia.domain.ports.in.GetMateriasByFacultadIdUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MateriaService {

    private final GetAllMateriaUseCase getAllMateriaUseCase;
    private final GetMateriasByFacultadIdUseCase getMateriasByFacultadIdUseCase;
    private final GetMateriaByUniqueUseCase getMateriaByUniqueUseCase;

    public List<Materia> findAll() {
        return getAllMateriaUseCase.getAll();
    }

    public List<Materia> findAllByFacultadId(Integer facultadId) {
        return getMateriasByFacultadIdUseCase.getByFacultadId(facultadId);
    }

    public Materia findByUnique(Integer facultadId, Integer planId, String materiaId) {
        return getMateriaByUniqueUseCase.getByUnique(facultadId, planId, materiaId)
                .orElseThrow(() -> new MateriaException(facultadId, planId, materiaId));
    }
}
