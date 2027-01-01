package um.tesoreria.core.hexagonal.compras.correlativo.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionOperations;
import um.tesoreria.core.hexagonal.compras.correlativo.domain.ports.in.ReservarCorrelativoAnualUseCase;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservarCorrelativoAnualUseCaseImplTest {

    private static final Integer EJERCICIO = 15;
    private static final Integer ANIO = 2026;

    @Mock
    private ReservarCorrelativoAnualUseCase.Operaciones operaciones;

    private ReservarCorrelativoAnualUseCaseImpl reserva;

    @BeforeEach
    void preparar() {
        reserva = new ReservarCorrelativoAnualUseCaseImpl(TransactionOperations.withoutTransaction());
    }

    @Test
    void incrementaElUltimoNumeroDeLaFilaExistente() {
        when(operaciones.exists(EJERCICIO)).thenReturn(true);
        when(operaciones.incrementarConLock(EJERCICIO)).thenReturn(Optional.of(5));

        assertThat(reserva.reservar(EJERCICIO, ANIO, operaciones)).isEqualTo(5);
        verify(operaciones, never()).crear(EJERCICIO, ANIO);
    }

    @Test
    void creaLaFilaDelEjercicioCuandoNoExisteYArrancaEnUno() {
        when(operaciones.exists(EJERCICIO)).thenReturn(false);
        when(operaciones.incrementarConLock(EJERCICIO)).thenReturn(Optional.of(1));

        assertThat(reserva.reservar(EJERCICIO, ANIO, operaciones)).isEqualTo(1);
        verify(operaciones).crear(EJERCICIO, ANIO);
    }

    @Test
    void siOtraTransaccionCreoLaFilaSigueConLaExistente() {
        when(operaciones.exists(EJERCICIO)).thenReturn(false);
        doThrow(new IllegalStateException("clave duplicada")).when(operaciones).crear(EJERCICIO, ANIO);
        when(operaciones.incrementarConLock(EJERCICIO)).thenReturn(Optional.of(8));

        assertThat(reserva.reservar(EJERCICIO, ANIO, operaciones)).isEqualTo(8);
        verify(operaciones).crear(EJERCICIO, ANIO);
    }

    @Test
    void sinFilaDespuesDeAsegurarFallaEnLugarDeInventarUnNumero() {
        when(operaciones.exists(EJERCICIO)).thenReturn(true);
        when(operaciones.incrementarConLock(EJERCICIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reserva.reservar(EJERCICIO, ANIO, operaciones))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("correlativo");
    }

    @Test
    void siElAseguradoFallaYNoHayFilaPropagaLaCausa() {
        when(operaciones.exists(EJERCICIO)).thenReturn(false);
        doThrow(new IllegalStateException("ejercicio inexistente"))
                .when(operaciones).crear(EJERCICIO, ANIO);
        when(operaciones.incrementarConLock(EJERCICIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reserva.reservar(EJERCICIO, ANIO, operaciones))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("correlativo")
                .hasRootCauseMessage("ejercicio inexistente");
    }

}
