package um.tesoreria.core.hexagonal.umhub.consulta.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDomicilioDatos;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaPersona;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaPersonaDatos;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.out.ConsultaPersonaGateway;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.out.UbicacionNombrePort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetConsultaPersonaUseCaseImplTest {

    private static final BigDecimal NUMERO = new BigDecimal("30123456");

    private final ConsultaPersonaGateway personaGateway = mock(ConsultaPersonaGateway.class);
    private final UbicacionNombrePort ubicacionNombrePort = mock(UbicacionNombrePort.class);

    private final GetConsultaPersonaUseCaseImpl useCase = new GetConsultaPersonaUseCaseImpl(
            personaGateway, ubicacionNombrePort);

    private ConsultaPersonaDatos persona(Integer documentoId, String apellido, String nombre) {
        return ConsultaPersonaDatos.builder()
                .personaId(NUMERO)
                .documentoId(documentoId)
                .apellido(apellido)
                .nombre(nombre)
                .sexo("F")
                .numeroPrefijo("")
                .numeroPosfijo("")
                .build();
    }

    @Test
    void resuelveIdentidadTiposYContactoPorNumeroSinTipo() {
        when(personaGateway.findByNumeroDocumento(NUMERO))
                .thenReturn(List.of(persona(1, "GARCIA", "Maria"), persona(8, "Garcia", "MARIA")));
        when(personaGateway.findDocumentoNombre(anyInt())).thenAnswer(call ->
                call.<Integer>getArgument(0) == 1 ? "LC" : "DNI");
        when(personaGateway.findDomicilioByPersonaId(NUMERO)).thenReturn(Optional.of(
                ConsultaDomicilioDatos.builder()
                        .facultadId(null).provinciaId(13).localidadId(255)
                        .calle("Av. San Martin").puerta("1234").codigoPostal("M5500")
                        .telefono("02614000000").movil("02615000000")
                        .emailPersonal("maria@example.com").emailInstitucional("mgarcia@um.edu.ar")
                        .build()));

        Optional<ConsultaPersona> result = useCase.findByNumeroDocumento(NUMERO);

        assertThat(result).isPresent();
        ConsultaPersona persona = result.get();
        assertThat(persona.getApellido()).isEqualTo("GARCIA");
        assertThat(persona.getDocumentos()).hasSize(2)
                .extracting("documentoId", "nombre")
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(1, "LC"),
                        org.assertj.core.groups.Tuple.tuple(8, "DNI"));
        assertThat(persona.getDomicilio()).isNotNull();
        assertThat(persona.getDomicilio().getEmailPersonal()).isEqualTo("maria@example.com");
        assertThat(persona.getDomicilio().getMovil()).isEqualTo("02615000000");
        assertThat(persona.getDomicilio().getProvinciaNombre()).isNull();
        assertThat(persona.getDomicilio().getLocalidadNombre()).isNull();
    }

    @Test
    void devuelveVacioCuandoElNumeroNoTienePersonas() {
        when(personaGateway.findByNumeroDocumento(NUMERO)).thenReturn(List.of());

        assertThat(useCase.findByNumeroDocumento(NUMERO)).isEmpty();
    }

    @Test
    void conTitularesDivergentesExponeSoloLaIdentidadPrimaria() {
        when(personaGateway.findByNumeroDocumento(NUMERO))
                .thenReturn(List.of(persona(1, "PEREZ", "Juan"), persona(8, "GARCIA", "Maria")));
        when(personaGateway.findDocumentoNombre(anyInt())).thenReturn("TIPO");
        when(personaGateway.findDomicilioByPersonaId(NUMERO)).thenReturn(Optional.empty());

        Optional<ConsultaPersona> result = useCase.findByNumeroDocumento(NUMERO);

        assertThat(result).isPresent();
        assertThat(result.get().getApellido()).isEqualTo("PEREZ");
        assertThat(result.get().getDocumentos())
                .extracting("documentoId").containsExactly(1);
    }

    @Test
    void nombreDeDocumentoFallidoNoRompeLaConsulta() {
        when(personaGateway.findByNumeroDocumento(NUMERO))
                .thenReturn(List.of(persona(8, "GARCIA", "Maria")));
        when(personaGateway.findDocumentoNombre(8)).thenThrow(new RuntimeException("documento inexistente"));
        when(personaGateway.findDomicilioByPersonaId(NUMERO)).thenReturn(Optional.empty());

        Optional<ConsultaPersona> result = useCase.findByNumeroDocumento(NUMERO);

        assertThat(result).isPresent();
        assertThat(result.get().getDocumentos()).singleElement()
                .satisfies(tipo -> assertThat(tipo.getNombre()).isNull());
        assertThat(result.get().getDomicilio()).isNull();
    }
}
