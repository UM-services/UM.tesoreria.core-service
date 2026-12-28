package um.tesoreria.core.hexagonal.personas.persona.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.FindPersonaKeysByFacultadesUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByFacultadUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieSpecialQueriesUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaChequeraGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.in.GetUsuarioChequeraFacultadesByUserIdUseCase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PersonaChequeraGatewayAdapter implements PersonaChequeraGateway {

    private final GetChequeraSerieByFacultadUseCase getChequeraSerieByFacultadUseCase;
    private final GetChequeraSerieByPersonaUseCase getChequeraSerieByPersonaUseCase;
    private final GetChequeraSerieSpecialQueriesUseCase getChequeraSerieSpecialQueriesUseCase;
    private final FindPersonaKeysByFacultadesUseCase findPersonaKeysByFacultadesUseCase;
    private final GetUsuarioChequeraFacultadesByUserIdUseCase getUsuarioChequeraFacultadesByUserIdUseCase;

    @Override
    public List<PersonaChequeraSerie> findAllByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId,
                                                                                    Integer facultadId,
                                                                                    Integer geograficaId) {
        return getChequeraSerieByFacultadUseCase
                .getAllByLectivoAndFacultadAndGeografica(lectivoId, facultadId, geograficaId).stream()
                .map(serie -> PersonaChequeraSerie.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .geograficaId(serie.getGeograficaId())
                        .alternativaId(serie.getAlternativaId())
                        .build())
                .toList();
    }

    @Override
    public List<PersonaChequeraSerie> findDeudoresByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId,
                                                                                        Integer facultadId,
                                                                                        Integer geograficaId) {
        return getChequeraSerieByFacultadUseCase.getAllDeudores(lectivoId, facultadId, geograficaId).stream()
                .map(serie -> PersonaChequeraSerie.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .geograficaId(serie.getGeograficaId())
                        .alternativaId(serie.getAlternativaId())
                        .build())
                .toList();
    }

    @Override
    public List<PersonaChequeraSerie> findAllByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId) {
        return getChequeraSerieByPersonaUseCase
                .getAllByPersonaIdAndDocumentoId(personaId, documentoId, null).stream()
                .map(serie -> PersonaChequeraSerie.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .geograficaId(serie.getGeograficaId())
                        .alternativaId(serie.getAlternativaId())
                        .build())
                .toList();
    }

    @Override
    public List<PersonaChequeraSerie> findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(BigDecimal personaId,
                                                                                               Integer documentoId,
                                                                                               Integer facultadId,
                                                                                               Integer lectivoId) {
        return getChequeraSerieByPersonaUseCase
                .getAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(personaId, documentoId, facultadId,
                        lectivoId).stream()
                .map(serie -> PersonaChequeraSerie.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .geograficaId(serie.getGeograficaId())
                        .alternativaId(serie.getAlternativaId())
                        .build())
                .toList();
    }

    @Override
    public List<PersonaChequeraSerie> findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId) {
        return getChequeraSerieByPersonaUseCase
                .getAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(personaId, documentoId,
                        facultadId, lectivoId).stream()
                .map(serie -> PersonaChequeraSerie.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .geograficaId(serie.getGeograficaId())
                        .alternativaId(serie.getAlternativaId())
                        .build())
                .toList();
    }

    @Override
    public Optional<PersonaChequeraSerie> findByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return getChequeraSerieSpecialQueriesUseCase
                .findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(personaId, documentoId,
                        facultadId, lectivoId, geograficaId)
                .map(serie -> PersonaChequeraSerie.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .geograficaId(serie.getGeograficaId())
                        .alternativaId(serie.getAlternativaId())
                        .build());
    }

    @Override
    public Optional<PersonaChequeraSerie> findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return getChequeraSerieSpecialQueriesUseCase
                .findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(personaId, documentoId,
                        facultadId, lectivoId, geograficaId)
                .map(serie -> PersonaChequeraSerie.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .geograficaId(serie.getGeograficaId())
                        .alternativaId(serie.getAlternativaId())
                        .build());
    }

    @Override
    public Optional<PersonaChequeraSerie> findPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId) {
        return getChequeraSerieSpecialQueriesUseCase
                .findPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(personaId,
                        documentoId, facultadId, lectivoId, geograficaId)
                .map(serie -> PersonaChequeraSerie.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .geograficaId(serie.getGeograficaId())
                        .alternativaId(serie.getAlternativaId())
                        .build());
    }

    @Override
    public Optional<PersonaChequeraSerie> findByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId,
            Integer tipoChequeraId) {
        return getChequeraSerieSpecialQueriesUseCase
                .findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraId(
                        personaId, documentoId, facultadId, lectivoId, geograficaId, tipoChequeraId)
                .map(serie -> PersonaChequeraSerie.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .geograficaId(serie.getGeograficaId())
                        .alternativaId(serie.getAlternativaId())
                        .build());
    }

    @Override
    public List<Integer> findFacultadesByUsuarioId(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return getUsuarioChequeraFacultadesByUserIdUseCase.getByUserId(userId).stream()
                .map(facultad -> facultad.getFacultadId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    @Override
    public List<String> findPersonaKeysByFacultades(List<Integer> facultadIds) {
        return findPersonaKeysByFacultadesUseCase.findPersonaKeysByFacultades(facultadIds);
    }

}
