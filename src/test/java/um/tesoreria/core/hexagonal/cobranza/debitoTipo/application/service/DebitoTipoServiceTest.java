package um.tesoreria.core.hexagonal.cobranza.debitoTipo.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.application.exception.DebitoTipoException;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.model.DebitoTipo;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.ports.in.GetDebitoTipoByIdUseCase;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DebitoTipoServiceTest {

    private final GetDebitoTipoByIdUseCase useCase = mock(GetDebitoTipoByIdUseCase.class);
    private final DebitoTipoService service = new DebitoTipoService(useCase);

    @Test
    void returnsExistingDebitoTipo() {
        DebitoTipo expected = DebitoTipo.builder().debitoTipoId(2).nombre("CBU").build();
        when(useCase.getDebitoTipoById(2)).thenReturn(Optional.of(expected));

        assertThat(service.findByDebitoTipoId(2)).isSameAs(expected);
    }

    @Test
    void throwsWhenMissing() {
        when(useCase.getDebitoTipoById(9)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByDebitoTipoId(9))
                .isInstanceOf(DebitoTipoException.class)
                .hasMessage("Cannot find DebitoTipo 9");
    }
}
