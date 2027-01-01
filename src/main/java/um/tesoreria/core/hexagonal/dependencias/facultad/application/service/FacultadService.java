package um.tesoreria.core.hexagonal.dependencias.facultad.application.service;

import java.math.BigDecimal;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import um.tesoreria.core.hexagonal.dependencias.facultad.application.exception.FacultadException;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivo;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivoSede;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadPersona;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.*;

@Service
@RequiredArgsConstructor
public class FacultadService {
    
    // Hexagonal Ports
    private final GetAllFacultadesUseCase getAllFacultadesUseCase;
    private final GetFacultadesFiltradasUseCase getFacultadesFiltradasUseCase;
    private final GetFacultadesConResponsableAcademicaUseCase getFacultadesConResponsableAcademicaUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetFacultadByGuaraniResponsableAcademicaUseCase getFacultadByGuaraniResponsableAcademicaUseCase;
    private final GetFacultadLectivosByLectivoUseCase getFacultadLectivosByLectivoUseCase;
    private final GetFacultadPersonasByPersonaUseCase getFacultadPersonasByPersonaUseCase;
    private final GetFacultadLectivoSedesByDisenhoUseCase getFacultadLectivoSedesByDisenhoUseCase;

    public List<Facultad> findAll() {
        return getAllFacultadesUseCase.getAll();
    }

    public List<Facultad> findFacultades() {
        return getFacultadesFiltradasUseCase.getFacultadesFiltradas();
    }

    public List<Facultad> findFacultadesConResponsableAcademica() {
        return getFacultadesConResponsableAcademicaUseCase.getFacultadesConResponsableAcademica();
    }

    public Facultad findByFacultadId(Integer facultadId) {
        return getFacultadByIdUseCase.getById(facultadId)
                .orElseThrow(() -> new FacultadException(facultadId));
    }

    public Facultad findByGuaraniResponsableAcademica(Integer responsableAcademica) {
        return getFacultadByGuaraniResponsableAcademicaUseCase
                .getByGuaraniResponsableAcademica(responsableAcademica)
                .orElseThrow(() -> new FacultadException(responsableAcademica));
    }

    public List<FacultadLectivo> findAllByLectivoId(Integer lectivoId) {
        return getFacultadLectivosByLectivoUseCase.getByLectivoId(lectivoId);
    }

    public List<FacultadPersona> findAllByPersona(BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        return getFacultadPersonasByPersonaUseCase.getByPersona(personaId, documentoId, lectivoId);
    }

    public List<FacultadLectivoSede> findAllByDisenho(Integer lectivoId, Integer geograficaId) {
        return getFacultadLectivoSedesByDisenhoUseCase.getByDisenho(lectivoId, geograficaId);
    }
}
