package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.extern;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadUrlUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class DomicilioExternoGatewayAdapterTest {

    @Test
    void leeElDomicilioExternoYMapeaTodosLosCampos() {
        var builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        GetFacultadUrlUseCase urlUseCase = mock(GetFacultadUrlUseCase.class);
        when(urlUseCase.getBaseUrl(15)).thenReturn("http://facultad:80");
        server.expect(requestTo("http://facultad:80/domicilio/38209918/1"))
                .andRespond(withSuccess("""
                        {"domicilioId":99,"personaId":38209918,"documentoId":1,
                         "fecha":"2026-11-02T00:00:00-03:00","calle":"Calle 1","puerta":"123",
                         "piso":"2","dpto":"A","telefono":"111","movil":"222","observaciones":"obs",
                         "codigoPostal":"5500","facultadId":15,"provinciaId":3,"localidadId":4,
                         "emailPersonal":"alumno@test.com","emailInstitucional":"inst@test.com",
                         "laboral":"","emailPagador":"pagador@test.com"}
                        """, MediaType.APPLICATION_JSON));

        var adapter = new DomicilioExternoGatewayAdapter(builder.build(), urlUseCase);
        Optional<Domicilio> result = adapter.findByUnique(15, new BigDecimal("38209918"), 1);

        assertThat(result).isPresent();
        Domicilio domicilio = result.get();
        assertThat(domicilio.getDomicilioId()).isNull();
        assertThat(domicilio.getPersonaId()).isEqualByComparingTo("38209918");
        assertThat(domicilio.getCalle()).isEqualTo("Calle 1");
        assertThat(domicilio.getFacultadId()).isEqualTo(15);
        assertThat(domicilio.getProvinciaId()).isEqualTo(3);
        assertThat(domicilio.getLocalidadId()).isEqualTo(4);
        assertThat(domicilio.getEmailPersonal()).isEqualTo("alumno@test.com");
        assertThat(domicilio.getEmailPagador()).isNull();
        server.verify();
    }

}
