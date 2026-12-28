package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaDeudaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaDeudaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChequeraCuotaDeudaQueryUseCaseImplTest {

    private final ChequeraCuotaDeudaService deudaService = mock(ChequeraCuotaDeudaService.class);
    private final ChequeraCuotaService chequeraCuotaService = mock(ChequeraCuotaService.class);
    private final ChequeraCuotaDeudaRepository repository = mock(ChequeraCuotaDeudaRepository.class);
    private final ChequeraCuotaDeudaQueryUseCaseImpl useCase =
            new ChequeraCuotaDeudaQueryUseCaseImpl(deudaService, chequeraCuotaService, repository);

    @Test
    void delegatesRangoQueriesToService() {
        OffsetDateTime desde = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        OffsetDateTime hasta = OffsetDateTime.parse("2026-01-31T00:00:00Z");
        List<ChequeraCuotaDeuda> expected = List.of(ChequeraCuotaDeuda.builder().chequeraCuotaId(1L).build());
        when(deudaService.findAllByRango(desde, hasta, false, null, chequeraCuotaService)).thenReturn(expected);
        when(deudaService.findAllByGrupoRango(2, desde, hasta, false, null, chequeraCuotaService)).thenReturn(expected);
        when(deudaService.findAllMacroByRango(desde, hasta, chequeraCuotaService)).thenReturn(expected);

        assertThat(useCase.findAllByRango(desde, hasta)).isSameAs(expected);
        assertThat(useCase.findAllByGrupoRango(2, desde, hasta)).isSameAs(expected);
        assertThat(useCase.findAllMacroByRango(desde, hasta)).isSameAs(expected);
    }

    @Test
    void delegatesReportQueriesToRepositoryWithOriginalFilters() {
        List<ChequeraCuotaDeuda> expected = List.of(ChequeraCuotaDeuda.builder().chequeraCuotaId(1L).build());
        OffsetDateTime limite = OffsetDateTime.parse("2026-02-01T00:00:00Z");
        when(repository.findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                1, 2, 2026, (byte) 0, (byte) 0, BigDecimal.ZERO)).thenReturn(expected);
        when(repository.findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                1, 37, 2, 2026, (byte) 0, (byte) 0, limite, BigDecimal.ZERO)).thenReturn(expected);
        when(repository.findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                1, 37, (byte) 0, (byte) 0, limite, BigDecimal.ZERO)).thenReturn(expected);

        assertThat(useCase.findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                1, 2, 2026, (byte) 0, (byte) 0, BigDecimal.ZERO)).isSameAs(expected);
        assertThat(useCase.findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                1, 37, 2, 2026, (byte) 0, (byte) 0, limite, BigDecimal.ZERO)).isSameAs(expected);
        assertThat(useCase.findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                1, 37, (byte) 0, (byte) 0, limite, BigDecimal.ZERO)).isSameAs(expected);
        verify(repository).findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                1, 2, 2026, (byte) 0, (byte) 0, BigDecimal.ZERO);
    }
}
