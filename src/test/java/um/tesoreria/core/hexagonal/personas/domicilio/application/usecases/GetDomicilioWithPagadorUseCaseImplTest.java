package um.tesoreria.core.hexagonal.personas.domicilio.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioPagadorGateway;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetDomicilioWithPagadorUseCaseImplTest {

    private static final BigDecimal PERSONA_ID = new BigDecimal("38209918");

    @Mock
    private DomicilioRepository repository;
    @Mock
    private DomicilioPagadorGateway pagadorGateway;

    @InjectMocks
    private GetDomicilioWithPagadorUseCaseImpl useCase;

    @Test
    void copiaElEmailDelPagadorCuandoVieneInformado() {
        when(pagadorGateway.findEmailPagador(15, PERSONA_ID, 1, 37))
                .thenReturn(Optional.of("pagador@test.com"));
        when(repository.findByUnique(PERSONA_ID, 1))
                .thenReturn(Optional.of(Domicilio.builder().domicilioId(5L).emailPersonal("alumno@test.com").build()));

        Domicilio domicilio = useCase.getDomicilioWithPagador(15, PERSONA_ID, 1, 37);

        assertThat(domicilio.getEmailPersonal()).isEqualTo("alumno@test.com");
        assertThat(domicilio.getEmailPagador()).isEqualTo("pagador@test.com");
    }

    @Test
    void noTocaElEmailDelPagadorSiNoHayDatoOMantieneElDomicilioInexistente() {
        when(pagadorGateway.findEmailPagador(15, PERSONA_ID, 1, 37)).thenReturn(Optional.empty());
        when(repository.findByUnique(PERSONA_ID, 1))
                .thenReturn(Optional.of(Domicilio.builder().domicilioId(5L).emailPagador("previo").build()));

        Domicilio domicilio = useCase.getDomicilioWithPagador(15, PERSONA_ID, 1, 37);

        assertThat(domicilio.getEmailPagador()).isEqualTo("previo");

        when(pagadorGateway.findEmailPagador(15, PERSONA_ID, 2, 37)).thenReturn(Optional.empty());
        when(repository.findByUnique(PERSONA_ID, 2)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getDomicilioWithPagador(15, PERSONA_ID, 2, 37))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Cannot find Domicilio");
    }

}
