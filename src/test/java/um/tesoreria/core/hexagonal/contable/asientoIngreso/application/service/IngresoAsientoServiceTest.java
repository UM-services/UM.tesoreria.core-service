package um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import um.tesoreria.core.hexagonal.contable.asientoIngreso.application.exception.IngresoAsientoException;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.IngresoAsiento;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.IngresoAsientoRepository;

class IngresoAsientoServiceTest {

    @Test
    void encuentraElMapaPorFechaYTipoDePagoORechazaConElMensajeLegacy() {
        IngresoAsientoRepository repository = mock(IngresoAsientoRepository.class);
        var service = new IngresoAsientoService(repository);
        OffsetDateTime fecha = OffsetDateTime.of(2026, 4, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        IngresoAsiento mapa = new IngresoAsiento(1L, 3, fecha, 7);
        when(repository.findByFechaContableAndTipoPagoId(fecha, 3)).thenReturn(Optional.of(mapa));

        assertThat(service.findByUnique(fecha, 3).getOrdenContable()).isEqualTo(7);

        when(repository.findByFechaContableAndTipoPagoId(fecha, 9)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findByUnique(fecha, 9))
                .isInstanceOfSatisfying(IngresoAsientoException.class,
                        e -> assertThat(e.getMessage()).isEqualTo("Cannot find IngresoAsiento: " + fecha + "/9"));
    }

}
