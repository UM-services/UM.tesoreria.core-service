package um.tesoreria.core.hexagonal.personas.domicilio.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.SincronizacionDomicilioUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioRepository;
import um.tesoreria.core.util.Tool;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class SincronizacionDomicilioUseCaseImpl implements SincronizacionDomicilioUseCase {
    private final DomicilioRepository repository;

    @Override
    public void actualizarEmailInstitucional(BigDecimal personaId, Integer documentoId, String email) {
        Domicilio domicilio = repository.findFirstByPersonaId(personaId).orElseGet(Domicilio::new);
        domicilio.setEmailInstitucional(email);
        if (domicilio.getDomicilioId() == null) {
            domicilio.setPersonaId(personaId);
            domicilio.setDocumentoId(documentoId);
            repository.create(domicilio);
        } else {
            repository.update(domicilio.getDomicilioId(), domicilio);
        }
    }

    @Override
    public void ensureSpoterDomicilio(BigDecimal personaId, Integer documentoId, String celular, Integer facultadId,
                                      String emailPersonal) {
        if (repository.findByUnique(personaId, documentoId).isPresent()) {
            return;
        }
        repository.create(Domicilio.builder().personaId(personaId).documentoId(documentoId)
                .fecha(Tool.hourAbsoluteArgentina()).calle("").puerta("").piso("").dpto("").telefono("")
                .movil(celular == null ? "" : celular).observaciones("").codigoPostal("")
                .facultadId(facultadId).emailPersonal(emailPersonal == null ? "" : emailPersonal)
                .emailInstitucional("").laboral("").emailPagador("").build());
    }
}
