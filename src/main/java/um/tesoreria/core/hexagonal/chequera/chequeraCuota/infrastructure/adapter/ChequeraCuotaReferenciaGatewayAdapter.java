package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaSerieClave;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaReferenciaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieClavesUseCase;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.ports.in.GetAllClaseChequeraByCursoUseCase;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.ports.in.GetAllClaseChequeraByPosgradoUseCase;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.ports.in.GetAllClaseChequeraByTituloUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetAllTipoChequeraByClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.ports.in.GetFacultadGrupoByGrupoUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraCuotaReferenciaGatewayAdapter implements ChequeraCuotaReferenciaGateway {

    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final GetChequeraSerieClavesUseCase getChequeraSerieClavesUseCase;
    private final GetChequeraSerieByPersonaUseCase getChequeraSerieByPersonaUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final GetFacultadGrupoByGrupoUseCase getFacultadGrupoByGrupoUseCase;
    private final GetAllClaseChequeraByPosgradoUseCase getAllClaseChequeraByPosgradoUseCase;
    private final GetAllClaseChequeraByCursoUseCase getAllClaseChequeraByCursoUseCase;
    private final GetAllClaseChequeraByTituloUseCase getAllClaseChequeraByTituloUseCase;
    private final GetAllTipoChequeraByClaseChequeraUseCase getAllTipoChequeraByClaseChequeraUseCase;

    @Override
    public Optional<Long> findChequeraIdByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> serie.getChequeraId());
    }

    @Override
    public List<Long> findChequeraIdsByPersona(BigDecimal personaId, Integer documentoId) {
        return getChequeraSerieByPersonaUseCase.getAllByPersona(personaId, documentoId).stream()
                .map(serie -> serie.getChequeraId())
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<Integer> findFacultadIdsByGrupo(Integer grupo) {
        return grupo == null ? List.of()
                : getFacultadGrupoByGrupoUseCase.getFacultadGrupoByGrupo(grupo).stream()
                .map(facultadGrupo -> facultadGrupo.getFacultadId())
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<Integer> findClaseChequeraIdsByPosgrado() {
        return getAllClaseChequeraByPosgradoUseCase.getAllClaseChequeraByPosgrado().stream()
                .map(clase -> clase.getClaseChequeraId())
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<Integer> findClaseChequeraIdsByCurso() {
        return getAllClaseChequeraByCursoUseCase.getAllClaseChequeraByCurso().stream()
                .map(clase -> clase.getClaseChequeraId())
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<Integer> findClaseChequeraIdsByTitulo() {
        return getAllClaseChequeraByTituloUseCase.getAllClaseChequeraByTitulo().stream()
                .map(clase -> clase.getClaseChequeraId())
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<Integer> findTipoChequeraIdsByClaseChequeraIds(List<Integer> claseChequeraIds) {
        if (claseChequeraIds == null || claseChequeraIds.isEmpty()) {
            return List.of();
        }
        return getAllTipoChequeraByClaseChequeraUseCase.getAllTipoChequeraByClaseChequeraIds(claseChequeraIds).stream()
                .map(tipo -> tipo.getTipoChequeraId())
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<ChequeraCuotaSerieClave> findClavesByLectivo(Integer lectivoId) {
        return lectivoId == null ? List.of()
                : getChequeraSerieClavesUseCase.findByLectivo(lectivoId).stream()
                .map(c -> new ChequeraCuotaSerieClave(c.chequeraId(), c.facultadId(), c.tipoChequeraId(), c.chequeraSerieId()))
                .toList();
    }

    @Override
    public List<ChequeraCuotaSerieClave> findClavesByFacultadLectivo(Integer facultadId, Integer lectivoId) {
        return facultadId == null || lectivoId == null ? List.of()
                : getChequeraSerieClavesUseCase.findByFacultadAndLectivo(facultadId, lectivoId).stream()
                .map(c -> new ChequeraCuotaSerieClave(c.chequeraId(), c.facultadId(), c.tipoChequeraId(), c.chequeraSerieId()))
                .toList();
    }

    @Override
    public List<ChequeraCuotaSerieClave> findClavesByGeografica(Integer geograficaId) {
        return geograficaId == null ? List.of()
                : getChequeraSerieClavesUseCase.findByGeografica(geograficaId).stream()
                .map(c -> new ChequeraCuotaSerieClave(c.chequeraId(), c.facultadId(), c.tipoChequeraId(), c.chequeraSerieId()))
                .toList();
    }

    @Override
    public List<ChequeraCuotaSerieClave> findClavesByFacultadLectivoGeografica(Integer facultadId, Integer lectivoId,
                                                                              Integer geograficaId) {
        return facultadId == null || lectivoId == null || geograficaId == null ? List.of()
                : getChequeraSerieClavesUseCase.findByFacultadAndLectivoAndGeografica(facultadId, lectivoId, geograficaId)
                .stream()
                .map(c -> new ChequeraCuotaSerieClave(c.chequeraId(), c.facultadId(), c.tipoChequeraId(), c.chequeraSerieId()))
                .toList();
    }

    @Override
    public List<ChequeraCuotaSerieClave> findClavesByFacultadTipoLectivoGeografica(Integer facultadId,
                                                                                  Integer tipoChequeraId,
                                                                                  Integer lectivoId,
                                                                                  Integer geograficaId) {
        return facultadId == null || tipoChequeraId == null || lectivoId == null || geograficaId == null ? List.of()
                : getChequeraSerieClavesUseCase.findByFacultadAndTipoAndLectivoAndGeografica(
                facultadId, tipoChequeraId, lectivoId, geograficaId).stream()
                .map(c -> new ChequeraCuotaSerieClave(c.chequeraId(), c.facultadId(), c.tipoChequeraId(), c.chequeraSerieId()))
                .toList();
    }

    @Override
    public Optional<String> findFacultadNombre(Integer facultadId) {
        return facultadId == null ? Optional.empty()
                : getFacultadByIdUseCase.getById(facultadId).map(facultad -> facultad.getNombre());
    }

    @Override
    public Optional<String> findTipoChequeraNombre(Integer tipoChequeraId) {
        return tipoChequeraId == null ? Optional.empty()
                : getTipoChequeraByIdUseCase.getTipoChequeraById(tipoChequeraId).map(tipo -> tipo.getNombre());
    }

    @Override
    public Optional<String> findLectivoNombre(Integer lectivoId) {
        return lectivoId == null ? Optional.empty()
                : getLectivoByIdUseCase.getLectivoById(lectivoId).map(lectivo -> lectivo.getNombre());
    }

}
