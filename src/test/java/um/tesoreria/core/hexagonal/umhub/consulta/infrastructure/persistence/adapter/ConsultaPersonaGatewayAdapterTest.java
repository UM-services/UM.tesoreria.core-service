package um.tesoreria.core.hexagonal.umhub.consulta.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.personas.documento.domain.model.Documento;
import um.tesoreria.core.hexagonal.personas.documento.domain.ports.in.GetDocumentoByIdUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByPersonaIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonasByNumeroUseCase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsultaPersonaGatewayAdapterTest {

    private final GetPersonasByNumeroUseCase personas = mock(GetPersonasByNumeroUseCase.class);
    private final GetDocumentoByIdUseCase documentos = mock(GetDocumentoByIdUseCase.class);
    private final GetDomicilioByPersonaIdUseCase domicilios = mock(GetDomicilioByPersonaIdUseCase.class);
    private final ConsultaPersonaGatewayAdapter adapter =
            new ConsultaPersonaGatewayAdapter(personas, documentos, domicilios);

    @Test
    void mapeaPersonasDomicilioYNombreDeDocumento() {
        BigDecimal numero = new BigDecimal("30123456");
        when(personas.findAllByNumeroDocumento(numero)).thenReturn(List.of(Persona.builder()
                .personaId(numero).documentoId(8).apellido("GARCIA").nombre("Maria").sexo("F")
                .numeroPrefijo("015").numeroPosfijo("5551234").build()));
        when(documentos.getDocumentoById(8)).thenReturn(Optional.of(Documento.builder()
                .documentoId(8).nombre("DNI").build()));
        when(domicilios.getFirstByPersonaId(numero)).thenReturn(Optional.of(Domicilio.builder()
                .facultadId(1).provinciaId(13).localidadId(255).calle("Av. San Martin").puerta("1234")
                .piso("2").dpto("A").codigoPostal("M5500").telefono("02614000000").movil("02615000000")
                .emailPersonal("maria@example.com").emailInstitucional("mgarcia@um.edu.ar").build()));

        assertThat(adapter.findByNumeroDocumento(numero)).singleElement().satisfies(p -> {
            assertThat(p.getPersonaId()).isEqualTo(numero);
            assertThat(p.getDocumentoId()).isEqualTo(8);
            assertThat(p.getApellido()).isEqualTo("GARCIA");
            assertThat(p.getNumeroPrefijo()).isEqualTo("015");
        });
        assertThat(adapter.findDocumentoNombre(8)).isEqualTo("DNI");
        assertThat(adapter.findDomicilioByPersonaId(numero)).get().satisfies(d -> {
            assertThat(d.getFacultadId()).isEqualTo(1);
            assertThat(d.getCalle()).isEqualTo("Av. San Martin");
            assertThat(d.getEmailInstitucional()).isEqualTo("mgarcia@um.edu.ar");
        });
    }

}
