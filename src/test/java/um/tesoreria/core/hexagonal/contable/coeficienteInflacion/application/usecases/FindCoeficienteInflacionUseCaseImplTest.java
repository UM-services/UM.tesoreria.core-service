package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.exception.CoeficienteInflacionNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.out.CoeficienteInflacionRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindCoeficienteInflacionUseCaseImplTest {

    @Mock
    private CoeficienteInflacionRepository repository;

    @Test
    void devuelveElCoeficienteDelMes() {
        CoeficienteInflacion coeficiente = CoeficienteInflacion.builder().coeficienteinflacionId(3L).anho(2026)
                .mes(5).coeficiente(new BigDecimal("1.0200")).build();
        when(repository.findByUnique(2026, 5)).thenReturn(Optional.of(coeficiente));

        assertThat(new FindCoeficienteInflacionUseCaseImpl(repository).findByUnique(2026, 5)).isSameAs(coeficiente);
    }

    @Test
    void sinRegistroLanzaNoEncontrado() {
        when(repository.findByUnique(2026, 5)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> new FindCoeficienteInflacionUseCaseImpl(repository).findByUnique(2026, 5))
                .isInstanceOf(CoeficienteInflacionNoEncontradoException.class)
                .hasMessageContaining("5/2026");
    }
}