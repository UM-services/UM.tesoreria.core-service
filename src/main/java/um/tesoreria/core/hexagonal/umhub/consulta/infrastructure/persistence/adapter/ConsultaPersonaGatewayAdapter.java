package um.tesoreria.core.hexagonal.umhub.consulta.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.documento.domain.ports.in.GetDocumentoByIdUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByPersonaIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonasByNumeroUseCase;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDomicilioDatos;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaPersonaDatos;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.out.ConsultaPersonaGateway;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ConsultaPersonaGatewayAdapter implements ConsultaPersonaGateway {

    private final GetPersonasByNumeroUseCase getPersonasByNumeroUseCase;
    private final GetDocumentoByIdUseCase getDocumentoByIdUseCase;
    private final GetDomicilioByPersonaIdUseCase getDomicilioByPersonaIdUseCase;

    @Override
    public List<ConsultaPersonaDatos> findByNumeroDocumento(BigDecimal numeroDocumento) {
        return getPersonasByNumeroUseCase.findAllByNumeroDocumento(numeroDocumento).stream()
                .map(persona -> ConsultaPersonaDatos.builder()
                        .personaId(persona.getPersonaId())
                        .documentoId(persona.getDocumentoId())
                        .apellido(persona.getApellido())
                        .nombre(persona.getNombre())
                        .sexo(persona.getSexo())
                        .numeroPrefijo(persona.getNumeroPrefijo())
                        .numeroPosfijo(persona.getNumeroPosfijo())
                        .build())
                .toList();
    }

    @Override
    public String findDocumentoNombre(Integer documentoId) {
        return getDocumentoByIdUseCase.getDocumentoById(documentoId)
                .map(documento -> documento.getNombre())
                .orElse(null);
    }

    @Override
    public Optional<ConsultaDomicilioDatos> findDomicilioByPersonaId(BigDecimal personaId) {
        return getDomicilioByPersonaIdUseCase.getFirstByPersonaId(personaId)
                .map(domicilio -> ConsultaDomicilioDatos.builder()
                        .facultadId(domicilio.getFacultadId())
                        .calle(domicilio.getCalle())
                        .puerta(domicilio.getPuerta())
                        .piso(domicilio.getPiso())
                        .dpto(domicilio.getDpto())
                        .codigoPostal(domicilio.getCodigoPostal())
                        .provinciaId(domicilio.getProvinciaId())
                        .localidadId(domicilio.getLocalidadId())
                        .telefono(domicilio.getTelefono())
                        .movil(domicilio.getMovil())
                        .emailPersonal(domicilio.getEmailPersonal())
                        .emailInstitucional(domicilio.getEmailInstitucional())
                        .build());
    }

}
