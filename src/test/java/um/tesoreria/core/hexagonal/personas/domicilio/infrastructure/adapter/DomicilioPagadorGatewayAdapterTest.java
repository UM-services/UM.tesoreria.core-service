package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDomicilioPago;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFull;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetInscripcionFullUseCase;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DomicilioPagadorGatewayAdapterTest {

    private static final BigDecimal PERSONA_ID = new BigDecimal("38209918");

    @Mock
    private GetInscripcionFullUseCase getInscripcionFullUseCase;

    @InjectMocks
    private DomicilioPagadorGatewayAdapter adapter;

    @Test
    void devuelveElEmailPersonalDelDomicilioPagoYVacioSiNoHayInscripcion() {
        when(getInscripcionFullUseCase.findInscripcionFull(15, PERSONA_ID, 1, 37))
                .thenReturn(PersonaInscripcionFull.builder()
                        .domicilioPago(PersonaDomicilioPago.builder().emailPersonal("pagador@test.com").build())
                        .build());
        when(getInscripcionFullUseCase.findInscripcionFull(15, PERSONA_ID, 2, 37)).thenReturn(null);

        assertThat(adapter.findEmailPagador(15, PERSONA_ID, 1, 37)).contains("pagador@test.com");
        assertThat(adapter.findEmailPagador(15, PERSONA_ID, 2, 37)).isEmpty();
    }

}
