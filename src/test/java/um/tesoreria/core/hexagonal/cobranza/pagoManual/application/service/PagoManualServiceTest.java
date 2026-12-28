package um.tesoreria.core.hexagonal.cobranza.pagoManual.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.application.exception.PagoManualException;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.CuotaPagoManual;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.PagoManual;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.PagoManualNuevo;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.SolicitudPagoManual;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.ports.out.PagoManualGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PagoManualServiceTest {

    @Mock
    private PagoManualGateway gateway;

    private PagoManualService service;

    @BeforeEach
    void setUp() {
        service = new PagoManualService(gateway);
        when(gateway.findCuotaById(99L)).thenReturn(Optional.of(cuota()));
        when(gateway.findImportesByCuota(any(), any(), any(), any(), any(), any())).thenReturn(List.of());
        when(gateway.nextOrden(any(), any(), any(), any(), any(), any())).thenReturn(0);
        when(gateway.createPago(any())).thenAnswer(invocation -> {
            PagoManualNuevo nuevo = invocation.getArgument(0);
            return new PagoManual(77L, nuevo.chequeraCuotaId(), nuevo.facultadId(), nuevo.tipoChequeraId(),
                    nuevo.chequeraSerieId(), nuevo.productoId(), nuevo.alternativaId(), nuevo.cuotaId(),
                    nuevo.fecha(), nuevo.importe(), nuevo.observaciones(), nuevo.tipoPagoId());
        });
    }

    @Test
    void registraElPagoYMarcarLaCuota() {
        PagoManual resultado = service.registrar(new SolicitudPagoManual(99L,
                OffsetDateTime.parse("2026-03-15T00:00:00Z"), new BigDecimal("100.00"),
                "Pago en efectivo", null));

        assertThat(resultado.chequeraPagoId()).isEqualTo(77L);
        assertThat(resultado.importe()).isEqualByComparingTo(new BigDecimal("100.00"));
        ArgumentCaptor<PagoManualNuevo> pago = ArgumentCaptor.forClass(PagoManualNuevo.class);
        verify(gateway).createPago(pago.capture());
        assertThat(pago.getValue().tipoPagoId()).isEqualTo(2);
        assertThat(pago.getValue().observaciones()).isEqualTo("Pago en efectivo");
        verify(gateway).marcarPago(6, 2, 123L, 1, 1, 1);
    }

    @Test
    void rechazaUnImporteMayorAlSaldo() {
        assertThatThrownBy(() -> service.registrar(new SolicitudPagoManual(99L,
                OffsetDateTime.parse("2026-03-15T00:00:00Z"), new BigDecimal("150.00"), "", null)))
                .isInstanceOf(PagoManualException.class)
                .hasMessageContaining("supera el saldo");
        verify(gateway, never()).createPago(any());
    }

    @Test
    void rechazaUnaCuotaYaPagada() {
        when(gateway.findImportesByCuota(any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of(new BigDecimal("100.00")));

        assertThatThrownBy(() -> service.registrar(new SolicitudPagoManual(99L,
                OffsetDateTime.parse("2026-03-15T00:00:00Z"), new BigDecimal("10.00"), "", null)))
                .isInstanceOf(PagoManualException.class)
                .hasMessageContaining("ya está pagada");
    }

    @Test
    void eliminaSoloPagosManuales() {
        PagoManual manual = new PagoManual(77L, 99L, 6, 2, 123L, 1, 1, 1,
                OffsetDateTime.parse("2026-03-15T00:00:00Z"), new BigDecimal("100.00"), "", 2);
        when(gateway.findPagoById(77L)).thenReturn(Optional.of(manual));

        service.eliminar(77L);

        verify(gateway).deletePago(77L);
        verify(gateway).marcarPago(6, 2, 123L, 1, 1, 1);
    }

    @Test
    void noEliminaUnPagoQueNoEsManual() {
        PagoManual automatico = new PagoManual(78L, 99L, 6, 2, 123L, 1, 1, 1, null, null, "", 4);
        when(gateway.findPagoById(78L)).thenReturn(Optional.of(automatico));

        assertThatThrownBy(() -> service.eliminar(78L))
                .isInstanceOf(PagoManualException.class)
                .hasMessageContaining("pagos manuales");
        verify(gateway, never()).deletePago(78L);
    }

    private CuotaPagoManual cuota() {
        return new CuotaPagoManual(99L, 6, 2, 123L, 1, 1, 1, 3, 2026,
                new BigDecimal("100.00"), (byte) 0);
    }

}
