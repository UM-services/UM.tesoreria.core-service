package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaEscalarUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoChequeraCuota;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.in.GetReservaVacanteEscalarUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MercadoPagoContextoReferenciaGatewayAdapterTest {

    private final GetChequeraCuotaEscalarUseCase cuotaUseCase = mock(GetChequeraCuotaEscalarUseCase.class);
    private final GetReservaVacanteEscalarUseCase reservaUseCase = mock(GetReservaVacanteEscalarUseCase.class);
    private final MercadoPagoContextoReferenciaGatewayAdapter adapter =
            new MercadoPagoContextoReferenciaGatewayAdapter(cuotaUseCase, reservaUseCase);

    @Test
    void mapeaLaCuotaEscalarSinAsociacionesAnidadas() {
        var vencimiento = OffsetDateTime.parse("2026-12-20T00:00:00Z");
        when(cuotaUseCase.getById(10L)).thenReturn(Optional.of(ChequeraCuota.builder()
                .chequeraCuotaId(10L).chequeraId(5L).facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                .productoId(4).alternativaId(1).cuotaId(5).mes(12).anho(2026).arancelTipoId(6)
                .vencimiento1(vencimiento).importe1(new BigDecimal("100.00"))
                .vencimiento2(vencimiento).importe2(new BigDecimal("110.00"))
                .vencimiento3(vencimiento).importe3(new BigDecimal("120.00"))
                .codigoBarras("cb").i2Of5("12").pagado((byte) 0).baja((byte) 0)
                .manual((byte) 0).compensada((byte) 0).tramoId(7).build()));

        MercadoPagoChequeraCuota cuota = adapter.findChequeraCuota(10L).orElseThrow();

        assertThat(cuota.getChequeraCuotaId()).isEqualTo(10L);
        assertThat(cuota.getChequeraId()).isEqualTo(5L);
        assertThat(cuota.getArancelTipoId()).isEqualTo(6);
        assertThat(cuota.getVencimiento3()).isEqualTo(vencimiento);
        assertThat(cuota.getImporte3()).isEqualByComparingTo("120.00");
        assertThat(cuota.getFacultad()).isNull();
        assertThat(cuota.getTipoChequera()).isNull();
        assertThat(cuota.getProducto()).isNull();
        assertThat(cuota.getChequeraSerie()).isNull();
    }

    @Test
    void mapeaLaReservaEscalarSinAsociacionesAnidadas() {
        UUID reservaId = UUID.randomUUID();
        OffsetDateTime vencimiento = OffsetDateTime.parse("2026-12-31T00:00:00Z");
        when(reservaUseCase.getById(reservaId)).thenReturn(Optional.of(ReservaVacante.builder()
                .reservaVacanteId(reservaId).personaUniqueId(99L).campanhaId(UUID.randomUUID())
                .estado("pendiente").importe(new BigDecimal("5000.00")).vencimiento(vencimiento)
                .notificacionPago(false).build()));

        MercadoPagoReservaVacante reserva = adapter.findReservaVacante(reservaId).orElseThrow();

        assertThat(reserva.getReservaVacanteId()).isEqualTo(reservaId);
        assertThat(reserva.getPersonaUniqueId()).isEqualTo(99L);
        assertThat(reserva.getEstado()).isEqualTo("pendiente");
        assertThat(reserva.getImporte()).isEqualByComparingTo("5000.00");
        assertThat(reserva.getCampanha()).isNull();
        assertThat(reserva.getPersona()).isNull();
        assertThat(reserva.getDomicilio()).isNull();
    }

    @Test
    void devuelveVacioSiLaCuotaNoExiste() {
        when(cuotaUseCase.getById(99L)).thenReturn(Optional.empty());
        assertThat(adapter.findChequeraCuota(99L)).isEmpty();
        assertThat(adapter.findChequeraCuota(null)).isEmpty();
    }

}
