package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.ChequeraAlternativaFileData;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.ChequeraSerieFileData;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.DomicilioFileData;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.PersonaFileData;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.out.PayPerTicFileGateway;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PayPerTicFileGatewayAdapter implements PayPerTicFileGateway {

    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final GetChequeraAlternativaByUniqueUseCase getChequeraAlternativaByUniqueUseCase;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final GetDomicilioByUniqueUseCase getDomicilioByUniqueUseCase;

    @Override
    public Optional<ChequeraSerieFileData> findChequeraSerie(Integer facultadId, Integer tipoChequeraId,
                                                            Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> new ChequeraSerieFileData(serie.getPersonaId(), serie.getDocumentoId()));
    }

    @Override
    public Optional<ChequeraAlternativaFileData> findChequeraAlternativa(Integer facultadId, Integer tipoChequeraId,
                                                                        Long chequeraSerieId, Integer productoId,
                                                                        Integer alternativaId) {
        return getChequeraAlternativaByUniqueUseCase.getChequeraAlternativaByUnique(facultadId, tipoChequeraId,
                        chequeraSerieId, productoId, alternativaId)
                .map(alternativa -> new ChequeraAlternativaFileData(alternativa.getTitulo()));
    }

    @Override
    public Optional<PersonaFileData> findPersona(BigDecimal personaId, Integer documentoId) {
        try {
            return Optional.of(getPersonaByUniqueUseCase.findByUnique(personaId, documentoId))
                    .map(persona -> new PersonaFileData(persona.getUniqueId(), persona.getPersonaId(),
                            persona.getDocumentoId(), persona.getApellido(), persona.getNombre()));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<DomicilioFileData> findDomicilio(BigDecimal personaId, Integer documentoId) {
        return getDomicilioByUniqueUseCase.findOptionalByUnique(personaId, documentoId)
                .map(domicilio -> new DomicilioFileData(domicilio.getEmailPersonal()));
    }

}
