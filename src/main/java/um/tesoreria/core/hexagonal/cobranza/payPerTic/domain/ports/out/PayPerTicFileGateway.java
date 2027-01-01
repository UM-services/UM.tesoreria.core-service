package um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.out;

import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.ChequeraAlternativaFileData;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.ChequeraSerieFileData;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.DomicilioFileData;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.PersonaFileData;

import java.math.BigDecimal;
import java.util.Optional;

public interface PayPerTicFileGateway {

    Optional<ChequeraSerieFileData> findChequeraSerie(Integer facultadId, Integer tipoChequeraId,
                                                     Long chequeraSerieId);

    Optional<ChequeraAlternativaFileData> findChequeraAlternativa(Integer facultadId, Integer tipoChequeraId,
                                                                 Long chequeraSerieId, Integer productoId,
                                                                 Integer alternativaId);

    Optional<PersonaFileData> findPersona(BigDecimal personaId, Integer documentoId);

    Optional<DomicilioFileData> findDomicilio(BigDecimal personaId, Integer documentoId);

}
