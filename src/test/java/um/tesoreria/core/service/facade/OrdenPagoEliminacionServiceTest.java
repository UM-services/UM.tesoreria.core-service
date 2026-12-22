package um.tesoreria.core.service.facade;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.exception.BancoMovimientoException;
import um.tesoreria.core.exception.EjercicioException;
import um.tesoreria.core.exception.OrdenPagoNoEliminableException;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.service.ProveedorMovimientoService;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.kotlin.model.BancoMovimiento;
import um.tesoreria.core.kotlin.model.Ejercicio;
import um.tesoreria.core.kotlin.model.EntregaDetalle;
import um.tesoreria.core.kotlin.model.ProveedorPago;
import um.tesoreria.core.kotlin.model.ProveedorValor;
import um.tesoreria.core.kotlin.model.ValorMovimiento;
import um.tesoreria.core.service.BancoMovimientoService;
import um.tesoreria.core.service.EjercicioService;
import um.tesoreria.core.service.EntregaDetalleService;
import um.tesoreria.core.service.ProveedorPagoService;
import um.tesoreria.core.service.ProveedorValorService;
import um.tesoreria.core.service.ValorMovimientoService;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdenPagoEliminacionServiceTest {

    private static final OffsetDateTime FECHA = OffsetDateTime.of(2019, 5, 10, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime FECHA_CERRADA = OffsetDateTime.of(2018, 12, 20, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock
    private ProveedorMovimientoService proveedorMovimientoService;
    @Mock
    private CompraService compraService;
    @Mock
    private EjercicioService ejercicioService;
    @Mock
    private ProveedorValorService proveedorValorService;
    @Mock
    private ValorMovimientoService valorMovimientoService;
    @Mock
    private ProveedorPagoService proveedorPagoService;
    @Mock
    private BancoMovimientoService bancoMovimientoService;
    @Mock
    private EntregaDetalleService entregaDetalleService;
    @Mock
    private SedeAccessValidator sedeAccessValidator;
    @Mock
    private OrdenPagoBloqueo bloqueo;
    @Mock
    private OrdenPagoAsientos asientos;
    @InjectMocks
    private OrdenPagoEliminacionService service;

    private static ProveedorMovimiento orden(Long id, Integer prefijo, OffsetDateTime anulada, Integer geografica) {
        return ProveedorMovimiento.builder()
                .proveedorMovimientoId(id)
                .comprobanteId(6)
                .prefijo(prefijo)
                .numeroComprobante(id)
                .fechaComprobante(FECHA)
                .importe(BigDecimal.TEN)
                .fechaAnulacion(anulada)
                .geograficaId(geografica)
                .nombreBeneficiario("Proveedor")
                .concepto("Concepto")
                .build();
    }

    private static ProveedorMovimiento factura(Long id, String cancelado) {
        return ProveedorMovimiento.builder()
                .proveedorMovimientoId(id)
                .comprobanteId(1)
                .prefijo(2019)
                .fechaComprobante(FECHA)
                .importe(new BigDecimal("100"))
                .cancelado(new BigDecimal(cancelado))
                .build();
    }

    private static ProveedorPago aplicacion(Long pagoId, Long facturaId, String importe) {
        ProveedorPago pago = new ProveedorPago();
        pago.setProveedorMovimientoIdPago(pagoId);
        pago.setProveedorMovimientoIdFactura(facturaId);
        pago.setImporteAplicado(new BigDecimal(importe));
        return pago;
    }

    private static Ejercicio ejercicio(int id, int bloqueado) {
        Ejercicio ejercicio = new Ejercicio();
        ejercicio.setEjercicioId(id);
        ejercicio.setBloqueado((byte) bloqueado);
        return ejercicio;
    }

    private static ValorMovimiento valor(Long id) {
        ValorMovimiento valor = new ValorMovimiento();
        valor.setValorMovimientoId(id);
        valor.setFechaEmision(FECHA);
        valor.setEstado("Anulado");
        return valor;
    }

    private void ejerciciosAbiertos() {
        when(ejercicioService.findByEjercicioId(2019)).thenReturn(ejercicio(2019, 0));
        when(ejercicioService.findByFecha(any())).thenReturn(ejercicio(2019, 0));
    }

    private ProveedorMovimiento anuladaSinNada(Long id) {
        ProveedorMovimiento anulada = orden(id, 2019, FECHA, 1);
        when(proveedorMovimientoService.findByProveedorMovimientoId(id)).thenReturn(anulada);
        lenient().when(proveedorPagoService.findAllByPago(id)).thenReturn(List.of());
        lenient().when(proveedorValorService.findAllByProveedorMovimientoId(id)).thenReturn(List.of());
        lenient().when(entregaDetalleService.findAllByProveedorMovimientoId(id)).thenReturn(List.of());
        return anulada;
    }

    private ValorMovimiento conValor(Long ordenId, Long valorId) {
        ProveedorValor pv = new ProveedorValor();
        pv.setProveedorMovimientoId(ordenId);
        pv.setValorMovimientoId(valorId);
        ValorMovimiento valor = valor(valorId);
        lenient().when(proveedorValorService.findAllByProveedorMovimientoId(ordenId)).thenReturn(List.of(pv));
        lenient().when(valorMovimientoService.findByValorMovimientoId(valorId)).thenReturn(valor);
        lenient().when(proveedorValorService.findAllByValorMovimientoId(valorId)).thenReturn(List.of(pv));
        return valor;
    }

    private void sinEfectos() {
        verify(compraService, never()).deleteComprobante(any());
    }

    @Test
    void bloqueaAntesDeLeerYEliminaUnaAnuladaConLaCascadaExistente() {
        anuladaSinNada(7L);
        ejerciciosAbiertos();

        var eliminada = service.eliminar(7L, 5L);

        assertThat(eliminada.proveedorMovimientoId()).isEqualTo(7L);
        assertThat(eliminada.motivo()).isEqualTo("ANULADA");
        InOrder orden = inOrder(bloqueo, proveedorMovimientoService, compraService);
        orden.verify(bloqueo).bloquear(7L);
        orden.verify(proveedorMovimientoService).findByProveedorMovimientoId(7L);
        orden.verify(compraService).deleteComprobante(7L);
        verify(sedeAccessValidator).validarGeografica(5L, 1);
    }

    @Test
    void rechazaUnaOrdenVigenteAunqueSeaUnSueldoEnCero() {
        ProveedorMovimiento vigente = orden(8L, 2019, null, 1);
        vigente.setNombreBeneficiario("Personal");
        vigente.setConcepto("Sueldos mayo");
        vigente.setNetoSinDescuento(BigDecimal.ZERO);
        when(proveedorMovimientoService.findByProveedorMovimientoId(8L)).thenReturn(vigente);

        assertThatThrownBy(() -> service.eliminar(8L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("NO_ELIMINABLE"));
        sinEfectos();
    }

    @Test
    void rechazaLoQueNoEsUnaOrdenDePago() {
        ProveedorMovimiento factura = orden(9L, 2019, FECHA, 1);
        factura.setComprobanteId(1);
        when(proveedorMovimientoService.findByProveedorMovimientoId(9L)).thenReturn(factura);

        assertThatThrownBy(() -> service.eliminar(9L, 5L)).isInstanceOf(OrdenPagoNoEliminableException.class);
        sinEfectos();
    }

    @Test
    void rechazaUnPrefijoSinEjercicioValidoEnVezDeTratarloComoAbierto() {
        ProveedorMovimiento sinEjercicio = orden(10L, 0, FECHA, 1);
        when(proveedorMovimientoService.findByProveedorMovimientoId(10L)).thenReturn(sinEjercicio);

        assertThatThrownBy(() -> service.eliminar(10L, 5L)).isInstanceOf(OrdenPagoNoEliminableException.class);

        ProveedorMovimiento inexistente = anuladaSinNada(11L);
        inexistente.setPrefijo(2099);
        when(ejercicioService.findByEjercicioId(2099)).thenThrow(new EjercicioException(2099));
        assertThatThrownBy(() -> service.eliminar(11L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("NO_ELIMINABLE"));
        sinEfectos();
    }

    @Test
    void rechazaUnEjercicioBloqueadoDeLaOrdenSinBorrarNada() {
        anuladaSinNada(12L);
        when(ejercicioService.findByEjercicioId(2019)).thenReturn(ejercicio(2019, 1));
        when(ejercicioService.findByFecha(any())).thenReturn(ejercicio(2019, 1));

        assertThatThrownBy(() -> service.eliminar(12L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class, e -> {
                    assertThat(e.getCodigo()).isEqualTo("EJERCICIO_BLOQUEADO");
                    assertThat(e.getMessage()).contains("2019");
                });
        sinEfectos();
    }

    @Test
    void rechazaSiUnaFacturaOUnValorCaenEnUnEjercicioCerrado() {
        anuladaSinNada(13L);
        ProveedorMovimiento facturaCerrada = factura(50L, "60");
        facturaCerrada.setFechaComprobante(FECHA_CERRADA);
        when(proveedorPagoService.findAllByPago(13L)).thenReturn(List.of(aplicacion(13L, 50L, "60")));
        when(proveedorPagoService.findAllByFactura(50L)).thenReturn(List.of(aplicacion(13L, 50L, "60")));
        when(proveedorMovimientoService.findByProveedorMovimientoId(50L)).thenReturn(facturaCerrada);
        when(ejercicioService.findByEjercicioId(2019)).thenReturn(ejercicio(2019, 0));
        when(ejercicioService.findByFecha(FECHA)).thenReturn(ejercicio(2019, 0));
        when(ejercicioService.findByFecha(FECHA_CERRADA)).thenReturn(ejercicio(2018, 1));

        assertThatThrownBy(() -> service.eliminar(13L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class, e -> {
                    assertThat(e.getCodigo()).isEqualTo("EJERCICIO_BLOQUEADO");
                    assertThat(e.getMessage()).contains("2018");
                });

        anuladaSinNada(14L);
        ValorMovimiento valor = conValor(14L, 90L);
        valor.setFechaEmision(FECHA_CERRADA);
        when(bancoMovimientoService.findByValorMovimientoId(90L)).thenThrow(new BancoMovimientoException());
        assertThatThrownBy(() -> service.eliminar(14L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("EJERCICIO_BLOQUEADO"));
        sinEfectos();
    }

    @Test
    void rechazaUnAsientoPropioDeLaOrden() {
        ProveedorMovimiento anulada = anuladaSinNada(15L);
        anulada.setFechaContable(FECHA);
        anulada.setOrdenContable(3);

        assertThatThrownBy(() -> service.eliminar(15L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("ASIENTO_PROPIO"));
        sinEfectos();
    }

    @Test
    void rechazaUnAsientoQueReferenciaALaOrdenAunqueFalteElPuntero() {
        anuladaSinNada(40L);
        when(asientos.referenciadaPorAsientos(40L)).thenReturn(true);

        assertThatThrownBy(() -> service.eliminar(40L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("ASIENTO_PROPIO"));
        sinEfectos();
    }

    @Test
    void rechazaUnValorQueNoFiguraAnuladoYUnaOrdenSinFechaDeComprobante() {
        anuladaSinNada(41L);
        conValor(41L, 96L).setEstado("Emitido");
        assertThatThrownBy(() -> service.eliminar(41L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("VALOR_NO_ANULADO"));

        ProveedorMovimiento sinFecha = anuladaSinNada(42L);
        sinFecha.setFechaComprobante(null);
        assertThatThrownBy(() -> service.eliminar(42L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("NO_ELIMINABLE"));
        sinEfectos();
    }

    @Test
    void rechazaSiLaFechaContableDeLaFacturaCaeEnUnEjercicioCerrado() {
        anuladaSinNada(43L);
        ProveedorMovimiento factura = factura(70L, "60");
        factura.setFechaContable(FECHA_CERRADA);
        when(proveedorPagoService.findAllByPago(43L)).thenReturn(List.of(aplicacion(43L, 70L, "60")));
        when(proveedorPagoService.findAllByFactura(70L)).thenReturn(List.of(aplicacion(43L, 70L, "60")));
        when(proveedorMovimientoService.findByProveedorMovimientoId(70L)).thenReturn(factura);
        when(ejercicioService.findByEjercicioId(2019)).thenReturn(ejercicio(2019, 0));
        when(ejercicioService.findByFecha(FECHA)).thenReturn(ejercicio(2019, 0));
        when(ejercicioService.findByFecha(FECHA_CERRADA)).thenReturn(ejercicio(2018, 1));

        assertThatThrownBy(() -> service.eliminar(43L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("EJERCICIO_BLOQUEADO"));
        sinEfectos();
    }

    @Test
    void rechazaUnValorConAsientoOContraasiento() {
        anuladaSinNada(16L);
        conValor(16L, 91L).setFechaContable(FECHA);
        assertThatThrownBy(() -> service.eliminar(16L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("ASIENTO_VALOR"));

        anuladaSinNada(17L);
        conValor(17L, 92L).setFechaContableAnulacion(FECHA);
        assertThatThrownBy(() -> service.eliminar(17L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("ASIENTO_VALOR"));
        sinEfectos();
    }

    @Test
    void rechazaUnValorCompartidoConOtraOrden() {
        anuladaSinNada(18L);
        conValor(18L, 93L);
        ProveedorValor deOtra = new ProveedorValor();
        deOtra.setProveedorMovimientoId(99L);
        deOtra.setValorMovimientoId(93L);
        ProveedorValor propio = new ProveedorValor();
        propio.setProveedorMovimientoId(18L);
        propio.setValorMovimientoId(93L);
        when(proveedorValorService.findAllByValorMovimientoId(93L)).thenReturn(List.of(propio, deOtra));

        assertThatThrownBy(() -> service.eliminar(18L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("VALOR_COMPARTIDO"));
        sinEfectos();
    }

    @Test
    void rechazaUnLibroBancoConciliadoOConAsiento() {
        anuladaSinNada(19L);
        conValor(19L, 94L);
        BancoMovimiento conciliado = new BancoMovimiento();
        conciliado.setFechaConciliacion(FECHA);
        when(bancoMovimientoService.findByValorMovimientoId(94L)).thenReturn(conciliado);
        assertThatThrownBy(() -> service.eliminar(19L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("BANCO_CONCILIADO"));

        anuladaSinNada(20L);
        conValor(20L, 95L);
        BancoMovimiento conAsiento = new BancoMovimiento();
        conAsiento.setFechaContable(FECHA);
        when(bancoMovimientoService.findByValorMovimientoId(95L)).thenReturn(conAsiento);
        assertThatThrownBy(() -> service.eliminar(20L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("ASIENTO_VALOR"));
        sinEfectos();
    }

    @Test
    void rechazaUnaOrdenConCostosAsignados() {
        anuladaSinNada(21L);
        when(entregaDetalleService.findAllByProveedorMovimientoId(21L)).thenReturn(List.of(new EntregaDetalle()));

        assertThatThrownBy(() -> service.eliminar(21L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("COSTOS_ASIGNADOS"));
        sinEfectos();
    }

    @Test
    void conPagosParcialesEliminaSiLaFacturaConservaLoAplicadoPorLasOtras() {
        anuladaSinNada(22L);
        when(proveedorPagoService.findAllByPago(22L)).thenReturn(List.of(aplicacion(22L, 60L, "60")));
        when(proveedorPagoService.findAllByFactura(60L))
                .thenReturn(List.of(aplicacion(22L, 60L, "60"), aplicacion(23L, 60L, "40")));
        when(proveedorMovimientoService.findByProveedorMovimientoId(60L)).thenReturn(factura(60L, "100"));
        ejerciciosAbiertos();

        service.eliminar(22L, 5L);

        verify(compraService).deleteComprobante(22L);
    }

    @Test
    void rechazaSiLaFacturaQuedariaPorDebajoDeLoQueLeAplicanLasOtrasOEnNegativo() {
        anuladaSinNada(24L);
        when(proveedorPagoService.findAllByPago(24L)).thenReturn(List.of(aplicacion(24L, 61L, "60")));
        when(proveedorPagoService.findAllByFactura(61L))
                .thenReturn(List.of(aplicacion(24L, 61L, "60"), aplicacion(25L, 61L, "40")));
        when(proveedorMovimientoService.findByProveedorMovimientoId(61L)).thenReturn(factura(61L, "60"));

        assertThatThrownBy(() -> service.eliminar(24L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("FACTURA_INCONSISTENTE"));

        anuladaSinNada(26L);
        when(proveedorPagoService.findAllByPago(26L)).thenReturn(List.of(aplicacion(26L, 62L, "60")));
        when(proveedorPagoService.findAllByFactura(62L)).thenReturn(List.of(aplicacion(26L, 62L, "60")));
        when(proveedorMovimientoService.findByProveedorMovimientoId(62L)).thenReturn(factura(62L, "-10"));
        assertThatThrownBy(() -> service.eliminar(26L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("FACTURA_INCONSISTENTE"));
        sinEfectos();
    }

    @Test
    void unaAplicacionHaciaUnaFacturaInexistenteSeRechazaComoFacturaIncoherente() {
        anuladaSinNada(44L);
        when(proveedorPagoService.findAllByPago(44L)).thenReturn(List.of(aplicacion(44L, 71L, "60")));
        when(proveedorMovimientoService.findByProveedorMovimientoId(71L))
                .thenThrow(new um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.exception.ProveedorMovimientoException(71L));

        assertThatThrownBy(() -> service.eliminar(44L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("FACTURA_INCONSISTENTE"));
        sinEfectos();
    }

    @Test
    void rechazaUnaOrdenDeOtroEjercicioEnElBorradoMasivo() {
        anuladaSinNada(27L);

        assertThatThrownBy(() -> service.eliminar(27L, 5L, 2020))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getMessage()).contains("2020"));
        sinEfectos();
    }

    @Test
    void unaSedeAjenaSeRechazaSinBorrarNada() {
        ProveedorMovimiento anulada = orden(28L, 2019, FECHA, 2);
        when(proveedorMovimientoService.findByProveedorMovimientoId(28L)).thenReturn(anulada);
        org.mockito.Mockito.doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "sede ajena"))
                .when(sedeAccessValidator).validarGeografica(5L, 2);

        assertThatThrownBy(() -> service.eliminar(28L, 5L)).isInstanceOf(ResponseStatusException.class);
        sinEfectos();
    }

    @Test
    void laListaSoloTraeAnuladasSinRepetirYMarcaElEjercicioBloqueado() {
        ProveedorMovimiento anulada = orden(30L, 2019, FECHA, 1);
        ProveedorMovimiento vigenteSueldo = orden(31L, 2019, null, 1);
        when(sedeAccessValidator.resolverGeografica(5L, null)).thenReturn(null);
        when(ejercicioService.findByEjercicioId(2019)).thenReturn(ejercicio(2019, 1));
        when(proveedorMovimientoService.findAllEliminables(2019))
                .thenReturn(List.of(anulada, vigenteSueldo, anulada));

        var lista = service.candidatas(2019, 5L);

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).proveedorMovimientoId()).isEqualTo(30L);
        assertThat(lista.get(0).ejercicioBloqueado()).isTrue();
    }

    @Test
    void laListaSeFiltraPorLaSedeDelUsuario() {
        ProveedorMovimiento propia = orden(32L, 2019, FECHA, 1);
        ProveedorMovimiento ajena = orden(33L, 2019, FECHA, 2);
        when(sedeAccessValidator.resolverGeografica(5L, null)).thenReturn(1);
        when(ejercicioService.findByEjercicioId(2019)).thenReturn(ejercicio(2019, 0));
        when(proveedorMovimientoService.findAllEliminables(2019)).thenReturn(List.of(propia, ajena));

        assertThat(service.candidatas(2019, 5L)).extracting("proveedorMovimientoId").containsExactly(32L);
    }
}
