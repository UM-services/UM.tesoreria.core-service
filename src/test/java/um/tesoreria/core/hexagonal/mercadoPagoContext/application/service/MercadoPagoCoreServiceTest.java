package um.tesoreria.core.hexagonal.mercadoPagoContext.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ChequeraCuotaCore;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.ChequeraCuotaCorePort;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoPreferenceGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MercadoPagoCoreServiceTest {

    @Mock ChequeraCuotaCorePort cuotaPort;
    @Mock MercadoPagoContextService contextService;
    @Mock VencimientoMercadoPagoResolver resolver;
    @Mock MercadoPagoPreferenceGateway preferenceGateway;

    @Test
    void creaContextoParaReservaVacante() {
        UUID reservaId = UUID.randomUUID();
        OffsetDateTime vencimiento = OffsetDateTime.parse("2026-12-31T00:00:00Z");
        when(contextService.add(any())).thenAnswer(inv -> {
            MercadoPagoContext c = inv.getArgument(0);
            c.setMercadoPagoContextId(5L);
            return c;
        });
        var service = new MercadoPagoCoreService(cuotaPort, contextService, resolver, preferenceGateway,
                new CuotaLockRegistry());

        var result = service.createContextVacante(reservaId, vencimiento, new BigDecimal("100.00"));

        assertThat(result.getMercadoPagoContextId()).isEqualTo(5L);
        assertThat(result.getReservaVacanteId()).isEqualTo(reservaId);
        assertThat(result.getFechaVencimiento()).isEqualTo(vencimiento);
        assertThat(result.getImporte()).isEqualByComparingTo("100.00");
        assertThat(result.getChanged()).isEqualTo((byte) 0);
        assertThat(result.getActivo()).isEqualTo((byte) 1);
    }

    @Test
    void makeContextCuotaArmaLaRespuestaConLaCuotaOriginal() {
        OffsetDateTime hoy = java.time.LocalDate.now().atStartOfDay()
                .atOffset(java.time.ZoneOffset.UTC);
        OffsetDateTime vencimiento = hoy.plusDays(10);
        Object raw = new Object();
        var cuota = new ChequeraCuotaCore(7L, 1, 2, 100L, 4, 1, 5, 12, 2026,
                (byte) 0, (byte) 0, (byte) 0, vencimiento, new BigDecimal("100.00"),
                vencimiento, new BigDecimal("110.00"), vencimiento, new BigDecimal("120.00"), raw);
        when(cuotaPort.findById(7L)).thenReturn(Optional.of(cuota));
        when(resolver.seleccionar(cuota, hoy)).thenReturn(
                new um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.VencimientoMercadoPago(
                        vencimiento, new BigDecimal("100.00")));
        when(contextService.findActiveByChequeraCuotaId(7L)).thenReturn(null);
        when(contextService.add(any())).thenAnswer(inv -> {
            MercadoPagoContext c = inv.getArgument(0);
            c.setMercadoPagoContextId(8L);
            return c;
        });
        var service = new MercadoPagoCoreService(cuotaPort, contextService, resolver, preferenceGateway,
                new CuotaLockRegistry());

        var result = service.makeContextCuota(7L);

        assertThat(result.getMercadoPagoContext().getMercadoPagoContextId()).isEqualTo(8L);
        assertThat(result.getMercadoPagoContext().getChequeraCuotaId()).isEqualTo(7L);
        assertThat(result.getChequeraCuota()).isSameAs(raw);
    }
}
