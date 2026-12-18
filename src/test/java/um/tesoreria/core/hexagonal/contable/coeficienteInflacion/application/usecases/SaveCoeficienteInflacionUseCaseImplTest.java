package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.out.CoeficienteInflacionRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SaveCoeficienteInflacionUseCaseImplTest {

    @Mock
    private CoeficienteInflacionRepository repository;

    private SaveCoeficienteInflacionUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new SaveCoeficienteInflacionUseCaseImpl(repository);
        when(repository.findByUnique(any(), any())).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void creaElCoeficienteSiElMesNoTieneRegistro() {
        useCase.guardar(2026, 3, new BigDecimal("1.0450"));

        ArgumentCaptor<CoeficienteInflacion> guardado = ArgumentCaptor.forClass(CoeficienteInflacion.class);
        verify(repository).save(guardado.capture());
        assertThat(guardado.getValue().getCoeficienteinflacionId()).isNull();
        assertThat(guardado.getValue().getAnho()).isEqualTo(2026);
        assertThat(guardado.getValue().getMes()).isEqualTo(3);
        assertThat(guardado.getValue().getCoeficiente()).isEqualByComparingTo("1.0450");
    }

    @Test
    void actualizaElRegistroExistenteSinCambiarSuId() {
        when(repository.findByUnique(2026, 3)).thenReturn(Optional.of(CoeficienteInflacion.builder()
                .coeficienteinflacionId(8L).anho(2026).mes(3).coeficiente(new BigDecimal("1.0100")).build()));

        CoeficienteInflacion guardado = useCase.guardar(2026, 3, new BigDecimal("1.0450"));

        assertThat(guardado.getCoeficienteinflacionId()).isEqualTo(8L);
        assertThat(guardado.getCoeficiente()).isEqualByComparingTo("1.0450");
    }

    @Test
    void rechazaUnCoeficienteNuloCeroONegativo() {
        assertThatThrownBy(() -> useCase.guardar(2026, 3, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> useCase.guardar(2026, 3, BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("mayor a 0");
        assertThatThrownBy(() -> useCase.guardar(2026, 3, new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void rechazaUnMesFueraDeRango() {
        assertThatThrownBy(() -> useCase.guardar(2026, 0, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("mes");
        assertThatThrownBy(() -> useCase.guardar(2026, 13, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> useCase.guardar(2026, null, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void rechazaUnAnioSinCuatroDigitos() {
        assertThatThrownBy(() -> useCase.guardar(null, 3, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("año");
        assertThatThrownBy(() -> useCase.guardar(0, 3, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> useCase.guardar(26, 3, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class);
        verify(repository, never()).save(any());
    }
}