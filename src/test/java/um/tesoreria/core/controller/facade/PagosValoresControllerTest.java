package um.tesoreria.core.controller.facade;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import um.tesoreria.core.hexagonal.comprobante.application.service.ComprobanteService;
import um.tesoreria.core.hexagonal.comprobante.domain.model.Comprobante;
import um.tesoreria.core.hexagonal.compras.proveedor.application.service.ProveedorService;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.Proveedor;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.service.ProveedorMovimientoService;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoValorRequest;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.application.service.ProveedorValorService;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.service.ValorMovimientoService;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.service.ValorService;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.Valor;
import um.tesoreria.core.service.facade.CompraService;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PagosValoresControllerTest {

    private static final Long OP_ID = 10L;
    private static final OffsetDateTime FECHA = OffsetDateTime.of(2026, 12, 3, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock private CompraService compraService;
    @Mock private ProveedorMovimientoService proveedorMovimientoService;
    @Mock private ProveedorValorService proveedorValorService;
    @Mock private ValorMovimientoService valorMovimientoService;
    @Mock private ValorService valorService;
    @Mock private ProveedorService proveedorService;
    @Mock private ComprobanteService comprobanteService;
    @Mock private um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.GetBancariaByIdUseCase getBancaria;

    private PagosValoresController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new PagosValoresController(compraService, proveedorMovimientoService, proveedorValorService,
                valorMovimientoService, valorService, proveedorService, comprobanteService, getBancaria);
    }

    @Test
    void agregaValoresConTitularDelProveedorYValidaLaCuenta() {
        when(proveedorMovimientoService.findByProveedorMovimientoId(OP_ID)).thenReturn(ordenPago());
        when(comprobanteService.findByComprobanteId(6)).thenReturn(comprobante());
        when(proveedorService.getByProveedorId(8)).thenReturn(Optional.of(proveedor()));
        when(proveedorValorService.findAllByProveedorMovimientoId(OP_ID)).thenReturn(List.of());
        when(valorService.getValorById(7)).thenReturn(valorTransferencia());
        when(getBancaria.getBancariaById(2L)).thenReturn(bancaria());
        when(valorMovimientoService.existsByBanco(7, 77L, 2L)).thenReturn(false);

        ResponseEntity<?> respuesta = controller.agregar(OP_ID, List.of(valor()));

        assertThat(respuesta.getStatusCode().value()).isEqualTo(200);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<um.tesoreria.core.kotlin.model.ValorMovimiento>> captor =
                ArgumentCaptor.forClass(List.class);
        verify(compraService).addValores(anyLong(), captor.capture());
        assertThat(captor.getValue()).hasSize(1);
        assertThat(captor.getValue().getFirst().getNombreTitular()).isEqualTo("PROVEEDOR SA");
        assertThat(captor.getValue().getFirst().getImporte()).isEqualByComparingTo("100.00");
    }

    @Test
    void rechazaUnValorDuplicadoSinPersistir() {
        when(proveedorMovimientoService.findByProveedorMovimientoId(OP_ID)).thenReturn(ordenPago());
        when(comprobanteService.findByComprobanteId(6)).thenReturn(comprobante());
        when(proveedorService.getByProveedorId(8)).thenReturn(Optional.of(proveedor()));
        when(proveedorValorService.findAllByProveedorMovimientoId(OP_ID)).thenReturn(List.of());
        when(valorService.getValorById(7)).thenReturn(valorTransferencia());
        when(getBancaria.getBancariaById(2L)).thenReturn(bancaria());
        when(valorMovimientoService.existsByBanco(7, 77L, 2L)).thenReturn(true);

        ResponseEntity<?> respuesta = controller.agregar(OP_ID, List.of(valor()));

        assertThat(respuesta.getStatusCode().value()).isEqualTo(422);
        assertThat(((Map<?, ?>) respuesta.getBody()).get("errores").toString())
                .contains("Valor YA Emitido");
        verify(compraService, never()).addValores(anyLong(), any());
    }

    private OrdenPagoValorRequest valor() {
        return new OrdenPagoValorRequest(7, 77L, FECHA, null, new BigDecimal("100.00"), 2L,
                "", "", "");
    }

    private ProveedorMovimiento ordenPago() {
        return ProveedorMovimiento.builder()
                .proveedorMovimientoId(OP_ID)
                .proveedorId(8)
                .nombreBeneficiario("PROVEEDOR SA")
                .comprobanteId(6)
                .prefijo(15)
                .numeroComprobante(100L)
                .importe(new BigDecimal("100.00"))
                .cancelado(BigDecimal.ZERO)
                .fechaComprobante(FECHA)
                .build();
    }

    private Comprobante comprobante() {
        return Comprobante.builder()
                .comprobanteId(6)
                .descripcion("Orden de Pago")
                .ordenPago((byte) 1)
                .debita((byte) 0)
                .build();
    }

    private Proveedor proveedor() {
        return Proveedor.builder()
                .proveedorId(8)
                .razonSocial("PROVEEDOR SA")
                .cuit("30-12345678-9")
                .ordenCheque("PROVEEDOR SA")
                .numeroCuenta(new BigDecimal("20101090099"))
                .build();
    }

    private Valor valorTransferencia() {
        return new Valor(7, "Transferencia", "Transferencia", 0, 0, null, null);
    }

    private um.tesoreria.core.hexagonal.contable.bancaria.domain.model.Bancaria bancaria() {
        return um.tesoreria.core.hexagonal.contable.bancaria.domain.model.Bancaria.builder()
                .bancariaId(2L)
                .banco("Banco")
                .numero("123")
                .numeroCuenta(new BigDecimal("10102040001"))
                .build();
    }
}
