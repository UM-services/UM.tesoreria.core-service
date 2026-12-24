package um.tesoreria.core.hexagonal.personas.domicilio.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.DomicilioFacultad;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioExternoGateway;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioFacultadGateway;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioRepository;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.UbicacionDomicilioPort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CaptureDomicilioUseCaseImplTest {

    private static final BigDecimal PERSONA_ID = new BigDecimal("38209918");

    @Mock
    private DomicilioRepository repository;
    @Mock
    private DomicilioFacultadGateway facultadGateway;
    @Mock
    private DomicilioExternoGateway externoGateway;
    @Mock
    private UbicacionDomicilioPort ubicacionDomicilioPort;

    @InjectMocks
    private CaptureDomicilioUseCaseImpl useCase;

    @Test
    void capturaLaPrimeraFacultadConCorreoYActualizaElExistente() {
        when(facultadGateway.findFacultades()).thenReturn(List.of(
                new DomicilioFacultad(15, null),
                new DomicilioFacultad(2, "servidor")));
        when(externoGateway.findByUnique(2, PERSONA_ID, 1)).thenReturn(Optional.of(Domicilio.builder()
                .personaId(PERSONA_ID).documentoId(1).facultadId(2).provinciaId(0).localidadId(0)
                .emailPersonal("alumno@test.com").build()));
        when(repository.findByUnique(PERSONA_ID, 1)).thenReturn(Optional.of(
                Domicilio.builder().domicilioId(7L).personaId(PERSONA_ID).documentoId(1).build()));

        Integer captured = useCase.capture(PERSONA_ID, 1);

        assertThat(captured).isEqualTo(2);
        verify(repository).create(org.mockito.ArgumentMatchers.argThat(domicilio ->
                domicilio.getDomicilioId().equals(7L)
                        && domicilio.getFacultadId().equals(2)
                        && domicilio.getProvinciaId().equals(1)
                        && domicilio.getLocalidadId().equals(1)
                        && domicilio.getEmailPersonal().equals("alumno@test.com")));
        verify(ubicacionDomicilioPort).sincronizarProvinciaYLocalidad(eq(2), eq(1), eq(1));
    }

    @Test
    void devuelveCeroSiNingunaFacultadTieneDatosCapturables() {
        when(facultadGateway.findFacultades()).thenReturn(List.of(new DomicilioFacultad(2, "servidor")));
        when(externoGateway.findByUnique(2, PERSONA_ID, 1)).thenReturn(Optional.of(Domicilio.builder()
                .personaId(PERSONA_ID).documentoId(1).emailPersonal("").emailInstitucional("").build()));

        assertThat(useCase.capture(PERSONA_ID, 1)).isZero();
        verify(repository, never()).create(any());
    }

}
