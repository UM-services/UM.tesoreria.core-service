package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.extern;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadUrlUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioExternoGateway;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.extern.dto.DomicilioFacultadResponse;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DomicilioExternoGatewayAdapter implements DomicilioExternoGateway {

    private final RestClient restClient;
    private final GetFacultadUrlUseCase getFacultadUrlUseCase;

    @Override
    public Optional<Domicilio> findByUnique(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        String baseUrl = getFacultadUrlUseCase.getBaseUrl(facultadId);
        log.info("CONSUMER[DomicilioFacultad] -> GET {}/domicilio/{}/{}", baseUrl, personaId, documentoId);
        DomicilioFacultadResponse response = restClient.get()
                .uri(baseUrl + "/domicilio/{personaId}/{documentoId}", personaId, documentoId)
                .retrieve()
                .body(DomicilioFacultadResponse.class);
        if (response == null) {
            return Optional.empty();
        }
        return Optional.of(Domicilio.builder()
                .domicilioId(null)
                .personaId(response.getPersonaId())
                .documentoId(response.getDocumentoId())
                .fecha(response.getFecha())
                .calle(response.getCalle())
                .puerta(response.getPuerta())
                .piso(response.getPiso())
                .dpto(response.getDpto())
                .telefono(response.getTelefono())
                .movil(response.getMovil())
                .observaciones(response.getObservaciones())
                .codigoPostal(response.getCodigoPostal())
                .facultadId(response.getFacultadId())
                .provinciaId(response.getProvinciaId())
                .localidadId(response.getLocalidadId())
                .emailPersonal(response.getEmailPersonal())
                .emailInstitucional(response.getEmailInstitucional())
                .laboral(response.getLaboral())
                .build());
    }

}
