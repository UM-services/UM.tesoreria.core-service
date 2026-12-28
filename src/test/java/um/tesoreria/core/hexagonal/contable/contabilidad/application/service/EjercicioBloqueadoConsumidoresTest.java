package um.tesoreria.core.hexagonal.contable.contabilidad.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.contabilidad.application.exception.EjercicioBloqueadoException;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EjercicioContable;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.ports.out.ContabilidadGateway;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Efecto del flag ejercicio.bloqueado en ContabilidadService (#408, E3). Simulación con Mockito, sin base. */
@ExtendWith(MockitoExtension.class)
class EjercicioBloqueadoConsumidoresTest {
    @Mock ContabilidadGateway gateway;
    @InjectMocks ContabilidadService contabilidad;

    final OffsetDateTime fecha = OffsetDateTime.parse("2026-06-30T00:00:00Z");
    final LocalDate dia = LocalDate.parse("2026-06-30");

    EjercicioContable ejercicio(int bloqueado) {
        return EjercicioContable.builder().ejercicioId(15)
                .fechaInicio(LocalDate.parse("2026-03-01")).fechaFinal(LocalDate.parse("2027-02-28"))
                .bloqueado((byte) bloqueado).build();
    }

    void existe(int bloqueado) {
        EjercicioContable e = ejercicio(bloqueado);
        lenient().when(gateway.findEjercicioByFecha(dia)).thenReturn(Optional.of(e));
    }

    @Test
    void saveAsientoConEjercicioBloqueadoLanzaEjercicioBloqueadoYNoEscribe() {
        existe(1);
        assertThatThrownBy(() -> contabilidad.saveAsiento(fecha, 1, null, "vinculo", List.of()))
                .isInstanceOf(EjercicioBloqueadoException.class);
        verify(gateway, never()).createAsiento(any(), any(), any(), any());
        verify(gateway, never()).createCuentaMovimiento(any());
    }

    @Test
    void saveAsientoConEjercicioAbiertoEscribeElAsiento() {
        existe(0);
        contabilidad.saveAsiento(fecha, 1, null, "vinculo", List.of());
        verify(gateway).createAsiento(fecha, 1, "vinculo", null);
        verify(gateway, never()).deleteAllCuentaMovimientoByIdIn(any());
    }

    @Test
    void deleteAsientoDesdeConEjercicioBloqueadoDevuelveFalseYNoBorra() {
        existe(1);
        assertThat(contabilidad.deleteAsientoDesde(fecha, 1, 1)).isFalse();
        verify(gateway, never()).deleteAsiento(any(), any());
        verify(gateway, never()).deleteAllCuentaMovimientoByIdIn(any());
    }

    @Test
    void deleteAsientoDesdeConEjercicioAbiertoBorraLosMovimientos() {
        existe(0);
        assertThat(contabilidad.deleteAsientoDesde(fecha, 1, 1)).isTrue();
        verify(gateway).deleteAsiento(fecha, 1);
        verify(gateway).findAllByAsiento(fecha, 1, 1, 2);
        verify(gateway).deleteAllCuentaMovimientoByIdIn(List.of());
    }

    @Test
    void elMensajeDeEjercicioBloqueadoSePuedeConstruir() {
        assertThat(new EjercicioBloqueadoException(fecha).getMessage()).contains("Ejercicio Bloqueado");
    }
}
