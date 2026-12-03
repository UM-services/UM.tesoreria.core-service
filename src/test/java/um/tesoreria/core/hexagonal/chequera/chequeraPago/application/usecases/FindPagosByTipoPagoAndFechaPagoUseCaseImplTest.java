package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindPagosByTipoPagoAndFechaPagoUseCaseImplTest {

    private static final OffsetDateTime FECHA = OffsetDateTime.of(2026, 11, 10, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock
    ChequeraPagoRepository repository;

    FindPagosByTipoPagoAndFechaPagoUseCaseImpl useCase;

    @BeforeEach
    void preparar() {
        useCase = new FindPagosByTipoPagoAndFechaPagoUseCaseImpl(repository);
    }

    @Test
    void consultaElDiaConTopeExclusivoEnLaMedianocheSiguiente() {
        when(repository.findAllByTipoPagoAndFechaGreaterThanEqualAndFechaLessThan(
                18, FECHA, FECHA.plusDays(1))).thenReturn(List.of());

        assertThat(useCase.findPagosByTipoPagoAndFechaPago(18, FECHA)).isEmpty();

        verify(repository).findAllByTipoPagoAndFechaGreaterThanEqualAndFechaLessThan(
                18, FECHA, FECHA.plusDays(1));
    }

    @Test
    void normalizaLaHoraDelDiaAlInicio() {
        OffsetDateTime conHora = OffsetDateTime.of(2026, 11, 10, 15, 30, 45, 123, ZoneOffset.UTC);
        when(repository.findAllByTipoPagoAndFechaGreaterThanEqualAndFechaLessThan(
                18, FECHA, FECHA.plusDays(1))).thenReturn(List.of());

        useCase.findPagosByTipoPagoAndFechaPago(18, conHora);

        verify(repository).findAllByTipoPagoAndFechaGreaterThanEqualAndFechaLessThan(
                18, FECHA, FECHA.plusDays(1));
    }

}
