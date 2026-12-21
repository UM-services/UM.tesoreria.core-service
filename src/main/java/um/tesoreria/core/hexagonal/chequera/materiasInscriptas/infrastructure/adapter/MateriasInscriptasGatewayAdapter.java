package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.ChequeraSerieMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.FacultadMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.InscripcionGuaraniMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.InscripcionMateriasSium;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.LectivoMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.MateriaCursadaSium;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.MateriaGuaraniCursada;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.TipoChequeraMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.ports.out.MateriasInscriptasGateway;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.extern.facultad.pendienteInfo.domain.ports.in.FindInscripcionMateriasUseCase;
import um.tesoreria.core.hexagonal.extern.guarani.cursada.domain.ports.in.FindInscripcionesGuaraniUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MateriasInscriptasGatewayAdapter implements MateriasInscriptasGateway {

    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final FindInscripcionMateriasUseCase findInscripcionMateriasUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final FindInscripcionesGuaraniUseCase findInscripcionesGuaraniUseCase;

    @Override
    public Optional<ChequeraSerieMaterias> findSerieByUnique(Integer facultadId, Integer tipoChequeraId,
                                                             Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> new ChequeraSerieMaterias(
                        serie.getFacultadId(),
                        serie.getTipoChequeraId(),
                        serie.getChequeraSerieId(),
                        serie.getLectivoId(),
                        serie.getGeograficaId(),
                        serie.getPersonaId(),
                        serie.getDocumentoId()));
    }

    @Override
    public Optional<TipoChequeraMaterias> findTipoChequera(Integer tipoChequeraId) {
        return getTipoChequeraByIdUseCase.getTipoChequeraById(tipoChequeraId)
                .map(tipo -> new TipoChequeraMaterias(tipo.getTipoChequeraId(),
                        tipo.getClaseChequera() == null ? null : tipo.getClaseChequera().getGrado()));
    }

    @Override
    public Optional<InscripcionMateriasSium> findInscripcionSium(Integer facultadId, Integer lectivoId,
                                                                  Integer geograficaId, BigDecimal personaId,
                                                                  Integer documentoId) {
        return findInscripcionMateriasUseCase
                .findByAlumno(facultadId, lectivoId, geograficaId, personaId, documentoId)
                .map(inscripcion -> new InscripcionMateriasSium(
                        inscripcion.curso(),
                        inscripcion.plan(),
                        inscripcion.carrera(),
                        inscripcion.observaciones(),
                        inscripcion.materias().stream()
                                .map(materia -> new MateriaCursadaSium(
                                        materia.facultadId(),
                                        materia.planId(),
                                        materia.materiaId(),
                                        materia.nombre(),
                                        materia.curso(),
                                        materia.periodo()))
                                .toList()));
    }

    @Override
    public Optional<FacultadMaterias> findFacultad(Integer facultadId) {
        return getFacultadByIdUseCase.getById(facultadId)
                .map(facultad -> new FacultadMaterias(facultad.getFacultadId(),
                        facultad.getGuaraniResponsableAcademica()));
    }

    @Override
    public Optional<LectivoMaterias> findLectivo(Integer lectivoId) {
        return getLectivoByIdUseCase.getLectivoById(lectivoId)
                .map(lectivo -> new LectivoMaterias(lectivo.getLectivoId(), lectivo.getFechaInicio()));
    }

    @Override
    public List<InscripcionGuaraniMaterias> findInscripcionesGuarani(String nroDocumento, Integer anioAcademico,
                                                                     Integer responsableAcademica) {
        return findInscripcionesGuaraniUseCase
                .findByDocumentoAndAnioAcademico(nroDocumento, anioAcademico, responsableAcademica)
                .stream()
                .map(inscripcion -> new InscripcionGuaraniMaterias(
                        inscripcion.propuesta(),
                        inscripcion.planVersion(),
                        inscripcion.carrera(),
                        inscripcion.cursoInscripcion(),
                        inscripcion.materias().stream()
                                .map(materia -> new MateriaGuaraniCursada(
                                        materia.actividadCodigo(),
                                        materia.nombre(),
                                        materia.curso(),
                                        materia.periodo(),
                                        materia.periodoLectivo()))
                                .toList()))
                .toList();
    }
}
