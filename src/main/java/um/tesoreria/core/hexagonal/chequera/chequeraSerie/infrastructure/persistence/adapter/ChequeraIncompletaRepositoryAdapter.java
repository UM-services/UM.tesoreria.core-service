package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraIncompleta;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraIncompletaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper.ChequeraViewMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraIncompletaRepository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetAllTipoChequeraByClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;

import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ChequeraIncompletaRepositoryAdapter implements ChequeraIncompletaRepository {

    private final JpaChequeraIncompletaRepository repository;
    private final ChequeraViewMapper mapper;
    private final GetAllTipoChequeraByClaseChequeraUseCase tipoChequeraUseCase;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;

    @Override
    public List<ChequeraIncompleta> findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraIdIn(
            Integer lectivoId, Integer facultadId, Integer geograficaId, Integer claseChequeraId) {
        List<Integer> tipos = tipoChequeraUseCase.getAllTipoChequeraByClaseChequera(claseChequeraId).stream()
                .map(t -> t.getTipoChequeraId()).toList();
        if (tipos.isEmpty()) {
            return List.of();
        }
        return repository.findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraIdIn(
                        lectivoId, facultadId, geograficaId, tipos).stream()
                .map(mapper::toDomain)
                .peek(this::enrich)
                .sorted(Comparator.comparing((ChequeraIncompleta c) -> c.getPersona() == null
                        || c.getPersona().getApellido() == null ? "" : c.getPersona().getApellido())
                        .thenComparing(c -> c.getPersona() == null || c.getPersona().getNombre() == null
                                ? "" : c.getPersona().getNombre()))
                .toList();
    }

    private void enrich(ChequeraIncompleta incompleta) {
        try {
            var persona = getPersonaByUniqueUseCase.findByUnique(incompleta.getPersonaId(),
                    incompleta.getDocumentoId());
            incompleta.setPersona(ChequeraIncompleta.PersonaResumen.builder()
                    .uniqueId(persona.getUniqueId()).personaId(persona.getPersonaId())
                    .documentoId(persona.getDocumentoId()).apellido(persona.getApellido())
                    .nombre(persona.getNombre()).sexo(persona.getSexo()).cuit(persona.getCuit()).build());
        } catch (RuntimeException e) {
            incompleta.setPersona(null);
        }
    }
}
