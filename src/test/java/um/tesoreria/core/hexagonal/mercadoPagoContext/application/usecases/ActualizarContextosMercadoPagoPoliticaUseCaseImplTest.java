package um.tesoreria.core.hexagonal.mercadoPagoContext.application.usecases;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.ActualizarContextosMercadoPagoPoliticaUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ActualizarContextosMercadoPagoPoliticaUseCaseImplTest {

    private final MercadoPagoContextRepository repository = mock(MercadoPagoContextRepository.class);
    private final ActualizarContextosMercadoPagoPoliticaUseCaseImpl useCase =
            new ActualizarContextosMercadoPagoPoliticaUseCaseImpl(repository);

    @Test
    void marcaSoloLosContextosActivosQueNoEstabanPendientes() {
        var pendiente = MercadoPagoContext.builder().mercadoPagoContextId(1L).chequeraCuotaId(10L)
                .changed((byte) 0).activo((byte) 1).build();
        var yaPendiente = MercadoPagoContext.builder().mercadoPagoContextId(2L).chequeraCuotaId(20L)
                .changed((byte) 1).activo((byte) 1).build();
        when(repository.findAllByChequeraCuotaIdInAndActivo(List.of(10L, 20L), (byte) 1))
                .thenReturn(List.of(pendiente, yaPendiente));

        var ids = useCase.marcarActivosPendientes(List.of(10L, 20L));

        assertThat(ids).containsExactlyInAnyOrder(10L, 20L);
        assertThat(pendiente.getChanged()).isEqualTo((byte) 1);
        ArgumentCaptor<List<MercadoPagoContext>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        assertThat(captor.getValue()).containsExactly(pendiente);
    }

    @Test
    void noGuardaNiConsultaSiNoHayCuotas() {
        assertThat(useCase.marcarActivosPendientes(List.of())).isEmpty();
        useCase.guardarPendientes(List.of());

        verify(repository, never()).findAllByChequeraCuotaIdInAndActivo(org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.anyByte());
        verify(repository, never()).saveAll(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void creaLosContextosPendientesActivos() {
        useCase.guardarPendientes(List.of(new ActualizarContextosMercadoPagoPoliticaUseCase.Solicitud(
                10L, OffsetDateTime.parse("2026-12-17T00:00:00Z"), new BigDecimal("150"))));

        ArgumentCaptor<List<MercadoPagoContext>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        assertThat(captor.getValue()).singleElement().satisfies(contexto -> {
            assertThat(contexto.getChequeraCuotaId()).isEqualTo(10L);
            assertThat(contexto.getFechaVencimiento())
                    .isEqualTo(OffsetDateTime.parse("2026-12-17T00:00:00Z"));
            assertThat(contexto.getImporte()).isEqualByComparingTo("150");
            assertThat(contexto.getChanged()).isEqualTo((byte) 1);
            assertThat(contexto.getActivo()).isEqualTo((byte) 1);
            assertThat(contexto.getImportePagado()).isEqualByComparingTo("0");
        });
    }
}
