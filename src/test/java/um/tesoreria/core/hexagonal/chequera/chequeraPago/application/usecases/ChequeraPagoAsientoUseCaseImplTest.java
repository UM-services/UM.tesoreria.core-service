package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoAsiento;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoAsientoRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChequeraPagoAsientoUseCaseImplTest {

    private final ChequeraPagoAsientoRepository repository = mock(ChequeraPagoAsientoRepository.class);
    private final ChequeraPagoAsientoUseCaseImpl useCase = new ChequeraPagoAsientoUseCaseImpl(repository);

    @Test
    void findDelegates() {
        OffsetDateTime fecha = OffsetDateTime.parse("2026-01-10T00:00:00Z");
        var expected = List.of(ChequeraPagoAsiento.builder().chequeraPagoAsientoId(1L).build());
        when(repository.findAllByTipoPagoIdAndFecha(3, fecha)).thenReturn(expected);

        assertThat(useCase.findAllByTipoPagoIdAndFecha(3, fecha)).isSameAs(expected);
    }

    @Test
    void deleteByFechaNormalizesUtcDayAndFlushes() {
        OffsetDateTime fecha = OffsetDateTime.parse("2026-01-10T23:30:00-03:00");

        useCase.deleteAllByFechaAndTipoPago(fecha, 18);

        ArgumentCaptor<OffsetDateTime> desde = ArgumentCaptor.forClass(OffsetDateTime.class);
        ArgumentCaptor<OffsetDateTime> hasta = ArgumentCaptor.forClass(OffsetDateTime.class);
        verify(repository).deleteAllByTipoPagoIdAndFechaGreaterThanEqualAndFechaLessThan(
                org.mockito.ArgumentMatchers.eq(18), desde.capture(), hasta.capture());
        assertThat(desde.getValue()).isEqualTo(OffsetDateTime.of(2026, 1, 11, 0, 0, 0, 0, ZoneOffset.UTC));
        assertThat(hasta.getValue()).isEqualTo(OffsetDateTime.of(2026, 1, 12, 0, 0, 0, 0, ZoneOffset.UTC));
        verify(repository).flush();
    }

    @Test
    void saveAllAndFlushDelegate() {
        var list = List.of(ChequeraPagoAsiento.builder().item(1).build());
        when(repository.saveAll(list)).thenReturn(list);

        assertThat(useCase.saveAll(list)).isSameAs(list);
        useCase.flush();
        verify(repository).flush();
    }
}
