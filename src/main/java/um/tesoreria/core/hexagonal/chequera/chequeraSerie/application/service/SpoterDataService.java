package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.SpoterDataException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.SpoterData;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.SpoterDataUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.SpoterDataRepository;

import java.math.BigDecimal;
import java.util.Optional;

@Service("chequeraSerieSpoterDataService")
@Slf4j
@RequiredArgsConstructor
public class SpoterDataService implements SpoterDataUseCase {

    private final SpoterDataRepository repository;

    public SpoterData findOne(BigDecimal personaId, Integer documentoId, Integer facultadId,
                              Integer geograficaId, Integer lectivoId) {
        log.info("Recovering Spoter: {}/{}/{}/{}/{}", personaId, documentoId, facultadId, geograficaId, lectivoId);
        return repository
                .findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndGeograficaIdAndLectivoId(personaId, documentoId,
                        facultadId, geograficaId, lectivoId)
                .orElseThrow(() -> new SpoterDataException(personaId, documentoId, facultadId, geograficaId,
                        lectivoId));
    }

    @Override
    public Optional<SpoterData> findOptionalByUnique(BigDecimal personaId, Integer documentoId, Integer facultadId,
                                                     Integer geograficaId, Integer lectivoId) {
        return repository.findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndGeograficaIdAndLectivoId(personaId,
                documentoId, facultadId, geograficaId, lectivoId);
    }

    @Override
    public SpoterData add(SpoterData spoterData) {
        return repository.save(spoterData);
    }

    @Override
    public SpoterData addSpoterData(Long spoterDataId, BigDecimal personaId, Integer documentoId, String apellido,
                                    String nombre, Integer facultadId, Integer geograficaId, Integer lectivoId,
                                    Integer planId, Integer carreraId, String emailPersonal, String celular,
                                    byte status, String message, Integer tipoChequeraId, Long chequeraSerieId,
                                    Integer alternativaId) {
        return repository.save(SpoterData.builder()
                .spoterDataId(spoterDataId)
                .personaId(personaId)
                .documentoId(documentoId)
                .apellido(apellido == null ? "" : apellido)
                .nombre(nombre == null ? "" : nombre)
                .facultadId(facultadId)
                .geograficaId(geograficaId)
                .lectivoId(lectivoId)
                .planId(planId)
                .carreraId(carreraId)
                .emailPersonal(emailPersonal == null ? "" : emailPersonal)
                .celular(celular == null ? "" : celular)
                .status(status)
                .message(message == null ? "" : message)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .alternativaId(alternativaId)
                .build());
    }
}
