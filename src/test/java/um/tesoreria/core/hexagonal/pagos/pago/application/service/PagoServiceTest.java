package um.tesoreria.core.hexagonal.pagos.pago.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import um.tesoreria.core.hexagonal.pagos.pago.domain.ports.out.PagoGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    private static final Long CONTEXTO_ID = 1L;
    private static final Long CUOTA_ID = 7L;
    private static final String PAGO_MP = "12345";
    private static final OffsetDateTime FECHA_PAGO = OffsetDateTime.of(2026, 10, 21, 12, 0, 0, 0, ZoneOffset.UTC);

    @Mock
    private PagoGateway gateway;

    @Test
    void elMismoPagoYaRegistradoEsUnNoOp() {
        when(gateway.findMercadoPagoContext(CONTEXTO_ID)).thenReturn(contexto(PAGO_MP));
        when(gateway.findPagoByIdMercadoPago(PAGO_MP)).thenReturn(Optional.of(pago(99L)));
        PagoService service = new PagoService(gateway);

        var resultado = service.registraPagoMP(CONTEXTO_ID);

        assertThat(resultado.getChequeraPagoId()).isEqualTo(99L);
        verify(gateway, never()).createPago(any());
        verify(gateway, never()).updateMercadoPagoContextChequeraPago(any(), any());
    }

    @Test
    void unPagoNuevoSeRegistraConElProximoOrden() {
        when(gateway.findMercadoPagoContext(CONTEXTO_ID)).thenReturn(contexto(PAGO_MP));
        when(gateway.findPagoByIdMercadoPago(PAGO_MP)).thenReturn(Optional.empty());
        when(gateway.findChequeraCuota(CUOTA_ID)).thenReturn(cuota((byte) 0));
        when(gateway.nextOrden(anyInt(), anyInt(), any(), anyInt(), anyInt(), anyInt())).thenReturn(3);
        when(gateway.createPago(any())).thenAnswer(inv -> {
            var req = (PagoGateway.PagoCreateData) inv.getArgument(0);
            return new PagoGateway.PagoData(99L, req.chequeraCuotaId(), req.facultadId(),
                    req.tipoChequeraId(), req.chequeraSerieId(), req.productoId(), req.alternativaId(),
                    req.cuotaId(), req.orden(), req.mes(), req.anho(), req.fecha(), req.acreditacion(),
                    req.importe(), "", req.archivo(), "", null, null, 0, req.tipoPagoId(),
                    req.idMercadoPago());
        });
        PagoService service = new PagoService(gateway);

        var resultado = service.registraPagoMP(CONTEXTO_ID);

        assertThat(resultado.getChequeraPagoId()).isEqualTo(99L);
        assertThat(resultado.getOrden()).isEqualTo(3);
        assertThat(resultado.getTipoPagoId()).isEqualTo(18);
        assertThat(resultado.getIdMercadoPago()).isEqualTo(PAGO_MP);
        assertThat(resultado.getChequeraCuotaId()).isEqualTo(CUOTA_ID);
        assertThat(resultado.getImporte()).isEqualByComparingTo("1500.00");
        verify(gateway).updateMercadoPagoContextChequeraPago(CONTEXTO_ID, 99L);
        verify(gateway).marcarPago(1, 2, 100L, 4, 1, 5);
    }

    @Test
    void unPagoDistintoSobreUnaCuotaYaPagadaSeRegistraIgual() {
        when(gateway.findMercadoPagoContext(CONTEXTO_ID)).thenReturn(contexto(PAGO_MP));
        when(gateway.findPagoByIdMercadoPago(PAGO_MP)).thenReturn(Optional.empty());
        when(gateway.findChequeraCuota(CUOTA_ID)).thenReturn(cuota((byte) 1));
        when(gateway.nextOrden(anyInt(), anyInt(), any(), anyInt(), anyInt(), anyInt())).thenReturn(3);
        when(gateway.createPago(any())).thenReturn(pago(99L));
        PagoService service = new PagoService(gateway);

        service.registraPagoMP(CONTEXTO_ID);

        verify(gateway).createPago(any());
    }

    @Test
    void elConflictoDeUnicidadSePropagaParaQueKafkaReintente() {
        when(gateway.findMercadoPagoContext(CONTEXTO_ID)).thenReturn(contexto(PAGO_MP));
        when(gateway.findPagoByIdMercadoPago(PAGO_MP)).thenReturn(Optional.empty());
        when(gateway.findChequeraCuota(CUOTA_ID)).thenReturn(cuota((byte) 0));
        when(gateway.nextOrden(anyInt(), anyInt(), any(), anyInt(), anyInt(), anyInt())).thenReturn(3);
        doThrow(new DataIntegrityViolationException("Duplicate entry '12345' for key 'uk_chequera_pago_id_mp'"))
                .when(gateway).createPago(any());

        assertThatThrownBy(() -> new PagoService(gateway).registraPagoMP(CONTEXTO_ID))
                .isInstanceOf(DataIntegrityViolationException.class);
        verify(gateway, never()).updateMercadoPagoContextChequeraPago(any(), any());
    }

    @Test
    void unContextoSinIdMercadoPagoFallaYNoCreaNada() {
        when(gateway.findMercadoPagoContext(CONTEXTO_ID)).thenReturn(contexto(null));

        assertThatThrownBy(() -> new PagoService(gateway).registraPagoMP(CONTEXTO_ID))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("sin idMercadoPago");
        verify(gateway, never()).createPago(any());
    }

    private PagoGateway.MercadoPagoContextData contexto(String idMercadoPago) {
        return new PagoGateway.MercadoPagoContextData(CONTEXTO_ID, CUOTA_ID, idMercadoPago, FECHA_PAGO,
                FECHA_PAGO, new BigDecimal("1500.00"));
    }

    private PagoGateway.ChequeraCuotaData cuota(byte pagado) {
        return new PagoGateway.ChequeraCuotaData(CUOTA_ID, 1, 2, 100L, 4, 1, 5, 10, 2026, pagado);
    }

    private PagoGateway.PagoData pago(Long id) {
        return new PagoGateway.PagoData(id, CUOTA_ID, 1, 2, 100L, 4, 1, 5, 3, 10, 2026, FECHA_PAGO,
                FECHA_PAGO, new BigDecimal("1500.00"), "", "MercadoPago", "", null, null, 0, 18, PAGO_MP);
    }
}
