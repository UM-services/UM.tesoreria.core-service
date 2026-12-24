package um.tesoreria.core.hexagonal.cobranza.debito.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.cobranza.debito.application.service.DebitoService;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GeneracionDebitoUseCaseImplTest {

    private final DebitoService debitoService = mock(DebitoService.class);
    private final GeneracionDebitoUseCaseImpl useCase = new GeneracionDebitoUseCaseImpl(debitoService);

    @Test
    void delegaConsultasYActualizacionesSobreElServicioDeDebito() {
        OffsetDateTime desde = OffsetDateTime.parse("2026-12-01T00:00:00Z");
        OffsetDateTime hasta = OffsetDateTime.parse("2026-12-31T23:59:59Z");
        Debito debito = Debito.builder().debitoId(9L).facultadId(2).tipoChequeraId(359)
                .chequeraSerieId(2550L).productoId(3).alternativaId(1).cuotaId(10).build();
        when(debitoService.findAllPendientes(desde, hasta, true, false, 2)).thenReturn(List.of(debito));
        when(debitoService.findAllByEnviados(2, 359, 2550L, 3, 1, 1)).thenReturn(List.of(debito));
        when(debitoService.findByDebitoId(9L)).thenReturn(debito);

        assertThat(useCase.findPendientes(desde, hasta, true, false, 2)).hasSize(1);
        assertThat(useCase.existsEnviadoByCuota(2, 359, 2550L, 3, 1, 10, 1)).isTrue();
        useCase.marcarFechaEnvio(9L, desde);

        assertThat(debito.getFechaEnvio()).isEqualTo(desde);
        verify(debitoService).update(debito, 9L);
    }

}
