package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;
import um.tesoreria.core.hexagonal.compras.compra.application.service.CompraService;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto.PagoValorRequest;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PagosValoresControllerTest {

    private static final Long OP_ID = 10L;
    private static final OffsetDateTime FECHA = OffsetDateTime.of(2026, 12, 3, 0, 0, 0, 0, ZoneOffset.UTC);

    private final CompraGateway gateway = mock(CompraGateway.class);
    private final CompraService compraService = mock(CompraService.class);
    private final PagosValoresController controller = new PagosValoresController(compraService, gateway);

    @Test
    void agregaValoresConTitularDelProveedorYValidaLaCuenta() {
        when(gateway.findMovimiento(OP_ID)).thenReturn(Optional.of(new CompraGateway.MovimientoData(
                OP_ID, 8, "PROVEEDOR SA", 15, 100L, new BigDecimal("100.00"), BigDecimal.ZERO,
                FECHA, null, null, null,
                new CompraGateway.ComprobanteData(6, "Orden de Pago", (byte) 1, (byte) 0),
                new CompraGateway.ProveedorData(8, "PROVEEDOR SA", "30-12345678-9",
                        new BigDecimal("20101090099"), "PROVEEDOR SA"))));
        when(gateway.findProveedor(8)).thenReturn(Optional.of(new CompraGateway.ProveedorData(
                8, "PROVEEDOR SA", "30-12345678-9", new BigDecimal("20101090099"), "PROVEEDOR SA")));
        when(gateway.findProveedorValoresByMovimiento(OP_ID)).thenReturn(List.of());
        when(gateway.findValor(7)).thenReturn(Optional.of(
                new CompraGateway.ValorData(7, "Transferencia", "Transferencia", new BigDecimal("11101010001"))));
        when(gateway.findBancariaNumeroCuenta(2L)).thenReturn(new BigDecimal("11101010001"));
        when(gateway.existsValorMovimientoByBanco(7, 77L, 2L)).thenReturn(false);

        ResponseEntity<?> respuesta = controller.agregar(OP_ID, List.of(valor()));

        assertThat(respuesta.getStatusCode().value()).isEqualTo(200);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CompraGateway.ValorMovimientoData>> captor = ArgumentCaptor.forClass(List.class);
        verify(compraService).addValores(anyLong(), captor.capture());
        assertThat(captor.getValue()).hasSize(1);
        assertThat(captor.getValue().getFirst().nombreTitular()).isEqualTo("PROVEEDOR SA");
        assertThat(captor.getValue().getFirst().importe()).isEqualByComparingTo("100.00");
    }

    @Test
    void rechazaUnValorDuplicadoSinPersistir() {
        when(gateway.findMovimiento(OP_ID)).thenReturn(Optional.of(new CompraGateway.MovimientoData(
                OP_ID, 8, "PROVEEDOR SA", 15, 100L, new BigDecimal("100.00"), BigDecimal.ZERO,
                FECHA, null, null, null,
                new CompraGateway.ComprobanteData(6, "Orden de Pago", (byte) 1, (byte) 0),
                new CompraGateway.ProveedorData(8, "PROVEEDOR SA", "30-12345678-9",
                        new BigDecimal("20101090099"), "PROVEEDOR SA"))));
        when(gateway.findProveedor(8)).thenReturn(Optional.of(new CompraGateway.ProveedorData(
                8, "PROVEEDOR SA", "30-12345678-9", new BigDecimal("20101090099"), "PROVEEDOR SA")));
        when(gateway.findProveedorValoresByMovimiento(OP_ID)).thenReturn(List.of());
        when(gateway.findValor(7)).thenReturn(Optional.of(
                new CompraGateway.ValorData(7, "Transferencia", "Transferencia", new BigDecimal("11101010001"))));
        when(gateway.findBancariaNumeroCuenta(2L)).thenReturn(new BigDecimal("11101010001"));
        when(gateway.existsValorMovimientoByBanco(7, 77L, 2L)).thenReturn(true);

        ResponseEntity<?> respuesta = controller.agregar(OP_ID, List.of(valor()));

        assertThat(respuesta.getStatusCode().value()).isEqualTo(422);
        assertThat(((Map<?, ?>) respuesta.getBody()).get("errores").toString())
                .contains("Valor YA Emitido");
        verify(compraService, never()).addValores(anyLong(), any());
    }

    private PagoValorRequest valor() {
        return new PagoValorRequest(7, 77L, FECHA, null, new BigDecimal("100.00"), 2L,
                "", "", "");
    }
}
