package um.tesoreria.core.hexagonal.compras.compra.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.OrdenPagoNoEliminableException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.OrdenPagoNoEncontradaException;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionSedePort;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway.AplicacionData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway.BancoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway.EjercicioData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway.MovimientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway.ValorData;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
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
    private OrdenPagoEliminacionGateway gateway;
    @Mock
    private OrdenPagoEliminacionSedePort sedePort;
    @Mock
    private CompraService compraService;

    private OrdenPagoEliminacionService service;

    @BeforeEach
    void setUp() {
        service = new OrdenPagoEliminacionService(gateway, sedePort, compraService);
    }

    private static MovimientoData orden(Long id, Integer prefijo, OffsetDateTime anulada, Integer geografica) {
        return movimiento(id, 6, prefijo, FECHA, null, anulada, BigDecimal.TEN, null, geografica);
    }

    private static MovimientoData movimiento(Long id, Integer comprobanteId, Integer prefijo,
                                             OffsetDateTime fechaComprobante, OffsetDateTime fechaContable,
                                             OffsetDateTime anulada, BigDecimal importe, BigDecimal cancelado,
                                             Integer geografica) {
        return new MovimientoData(id, comprobanteId, prefijo, id, fechaComprobante, fechaContable, anulada,
                "Proveedor", "Concepto", importe, cancelado, geografica);
    }

    private static MovimientoData factura(Long id, String cancelado) {
        return factura(id, cancelado, FECHA, null);
    }

    private static MovimientoData factura(Long id, String cancelado, OffsetDateTime fecha, OffsetDateTime fechaContable) {
        return movimiento(id, 1, 2019, fecha, fechaContable, null, new BigDecimal("100"), new BigDecimal(cancelado), null);
    }

    private static AplicacionData aplicacion(Long pagoId, Long facturaId, String importe) {
        return new AplicacionData(null, pagoId, facturaId, new BigDecimal(importe));
    }

    private static ValorData valor(Long id, String estado, OffsetDateTime emision, OffsetDateTime contable,
                                   OffsetDateTime contraasiento) {
        return new ValorData(id, estado, emision, null, contable, contraasiento);
    }

    private void ejerciciosAbiertos() {
        when(gateway.findEjercicio(2019)).thenReturn(Optional.of(new EjercicioData(2019, false)));
        when(gateway.findEjercicioByFecha(any())).thenReturn(Optional.of(new EjercicioData(2019, false)));
    }

    private MovimientoData anuladaSinNada(Long id) {
        return anulada(orden(id, 2019, FECHA, 1));
    }

    private MovimientoData anulada(MovimientoData orden) {
        Long id = orden.proveedorMovimientoId();
        when(gateway.findMovimiento(id)).thenReturn(Optional.of(orden));
        lenient().when(gateway.findAplicacionesByOrden(id)).thenReturn(List.of());
        lenient().when(gateway.findValorMovimientoIdsByOrden(id)).thenReturn(List.of());
        return orden;
    }

    private void conValor(Long ordenId, ValorData valor) {
        lenient().when(gateway.findValorMovimientoIdsByOrden(ordenId)).thenReturn(List.of(valor.valorMovimientoId()));
        lenient().when(gateway.findValorMovimiento(valor.valorMovimientoId())).thenReturn(Optional.of(valor));
        lenient().when(gateway.findOrdenIdsByValorMovimiento(valor.valorMovimientoId())).thenReturn(List.of(ordenId));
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
        InOrder orden = inOrder(gateway, compraService);
        orden.verify(gateway).bloquear(7L);
        orden.verify(gateway).findMovimiento(7L);
        orden.verify(compraService).deleteComprobante(7L);
        verify(sedePort).validarGeografica(5L, 1);
    }

    @Test
    void unaOrdenInexistenteOYaEliminadaSeInformaComoNoEncontrada() {
        when(gateway.findMovimiento(6L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(6L, 5L)).isInstanceOf(OrdenPagoNoEncontradaException.class);
        sinEfectos();
    }

    @Test
    void rechazaUnaOrdenVigenteAunqueSeaUnSueldoEnCero() {
        MovimientoData vigente = new MovimientoData(8L, 6, 2019, 8L, FECHA, null, null, "Personal",
                "Sueldos mayo", BigDecimal.ZERO, null, 1);
        when(gateway.findMovimiento(8L)).thenReturn(Optional.of(vigente));

        assertThatThrownBy(() -> service.eliminar(8L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("NO_ELIMINABLE"));
        sinEfectos();
    }

    @Test
    void rechazaLoQueNoEsUnaOrdenDePago() {
        when(gateway.findMovimiento(9L)).thenReturn(Optional.of(movimiento(9L, 1, 2019, FECHA, null, FECHA,
                BigDecimal.TEN, null, 1)));

        assertThatThrownBy(() -> service.eliminar(9L, 5L)).isInstanceOf(OrdenPagoNoEliminableException.class);
        sinEfectos();
    }

    @Test
    void rechazaUnPrefijoSinEjercicioValidoEnVezDeTratarloComoAbierto() {
        when(gateway.findMovimiento(10L)).thenReturn(Optional.of(orden(10L, 0, FECHA, 1)));

        assertThatThrownBy(() -> service.eliminar(10L, 5L)).isInstanceOf(OrdenPagoNoEliminableException.class);

        anulada(orden(11L, 2099, FECHA, 1));
        when(gateway.findEjercicio(2099)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.eliminar(11L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("NO_ELIMINABLE"));
        sinEfectos();
    }

    @Test
    void rechazaUnEjercicioBloqueadoDeLaOrdenSinBorrarNada() {
        anuladaSinNada(12L);
        when(gateway.findEjercicio(2019)).thenReturn(Optional.of(new EjercicioData(2019, true)));
        when(gateway.findEjercicioByFecha(any())).thenReturn(Optional.of(new EjercicioData(2019, true)));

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
        when(gateway.findAplicacionesByOrden(13L)).thenReturn(List.of(aplicacion(13L, 50L, "60")));
        when(gateway.findAplicacionesByFactura(50L)).thenReturn(List.of(aplicacion(13L, 50L, "60")));
        when(gateway.findMovimiento(50L)).thenReturn(Optional.of(factura(50L, "60", FECHA_CERRADA, null)));
        when(gateway.findEjercicio(2019)).thenReturn(Optional.of(new EjercicioData(2019, false)));
        when(gateway.findEjercicioByFecha(FECHA)).thenReturn(Optional.of(new EjercicioData(2019, false)));
        when(gateway.findEjercicioByFecha(FECHA_CERRADA)).thenReturn(Optional.of(new EjercicioData(2018, true)));

        assertThatThrownBy(() -> service.eliminar(13L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class, e -> {
                    assertThat(e.getCodigo()).isEqualTo("EJERCICIO_BLOQUEADO");
                    assertThat(e.getMessage()).contains("2018");
                });

        anuladaSinNada(14L);
        conValor(14L, valor(90L, "Anulado", FECHA_CERRADA, null, null));
        when(gateway.findBancoMovimientoByValorMovimiento(90L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.eliminar(14L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("EJERCICIO_BLOQUEADO"));
        sinEfectos();
    }

    @Test
    void rechazaUnAsientoPropioDeLaOrden() {
        anulada(movimiento(15L, 6, 2019, FECHA, FECHA, FECHA, BigDecimal.TEN, null, 1));

        assertThatThrownBy(() -> service.eliminar(15L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("ASIENTO_PROPIO"));
        sinEfectos();
    }

    @Test
    void rechazaUnAsientoQueReferenciaALaOrdenAunqueFalteElPuntero() {
        anuladaSinNada(40L);
        when(gateway.referenciadaPorAsientos(40L)).thenReturn(true);

        assertThatThrownBy(() -> service.eliminar(40L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("ASIENTO_PROPIO"));
        sinEfectos();
    }

    @Test
    void rechazaUnValorQueNoFiguraAnuladoYUnaOrdenSinFechaDeComprobante() {
        anuladaSinNada(41L);
        conValor(41L, valor(96L, "Emitido", FECHA, null, null));
        assertThatThrownBy(() -> service.eliminar(41L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("VALOR_NO_ANULADO"));

        anulada(movimiento(42L, 6, 2019, null, null, FECHA, BigDecimal.TEN, null, 1));
        assertThatThrownBy(() -> service.eliminar(42L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("NO_ELIMINABLE"));
        sinEfectos();
    }

    @Test
    void unValorInexistenteSeRechazaSinBorrarNada() {
        anuladaSinNada(45L);
        when(gateway.findValorMovimientoIdsByOrden(45L)).thenReturn(List.of(97L));
        when(gateway.findValorMovimiento(97L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(45L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("NO_ELIMINABLE"));
        sinEfectos();
    }

    @Test
    void rechazaSiLaFechaContableDeLaFacturaCaeEnUnEjercicioCerrado() {
        anuladaSinNada(43L);
        when(gateway.findAplicacionesByOrden(43L)).thenReturn(List.of(aplicacion(43L, 70L, "60")));
        when(gateway.findAplicacionesByFactura(70L)).thenReturn(List.of(aplicacion(43L, 70L, "60")));
        when(gateway.findMovimiento(70L)).thenReturn(Optional.of(factura(70L, "60", FECHA, FECHA_CERRADA)));
        when(gateway.findEjercicio(2019)).thenReturn(Optional.of(new EjercicioData(2019, false)));
        when(gateway.findEjercicioByFecha(FECHA)).thenReturn(Optional.of(new EjercicioData(2019, false)));
        when(gateway.findEjercicioByFecha(FECHA_CERRADA)).thenReturn(Optional.of(new EjercicioData(2018, true)));

        assertThatThrownBy(() -> service.eliminar(43L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("EJERCICIO_BLOQUEADO"));
        sinEfectos();
    }

    @Test
    void rechazaUnValorConAsientoOContraasiento() {
        anuladaSinNada(16L);
        conValor(16L, valor(91L, "Anulado", FECHA, FECHA, null));
        assertThatThrownBy(() -> service.eliminar(16L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("ASIENTO_VALOR"));

        anuladaSinNada(17L);
        conValor(17L, valor(92L, "Anulado", FECHA, null, FECHA));
        assertThatThrownBy(() -> service.eliminar(17L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("ASIENTO_VALOR"));
        sinEfectos();
    }

    @Test
    void rechazaUnValorCompartidoConOtraOrden() {
        anuladaSinNada(18L);
        conValor(18L, valor(93L, "Anulado", FECHA, null, null));
        when(gateway.findOrdenIdsByValorMovimiento(93L)).thenReturn(List.of(18L, 99L));

        assertThatThrownBy(() -> service.eliminar(18L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("VALOR_COMPARTIDO"));
        sinEfectos();
    }

    @Test
    void rechazaUnLibroBancoConciliadoOConAsiento() {
        anuladaSinNada(19L);
        conValor(19L, valor(94L, "Anulado", FECHA, null, null));
        when(gateway.findBancoMovimientoByValorMovimiento(94L))
                .thenReturn(Optional.of(new BancoData(1L, FECHA, FECHA, null)));
        assertThatThrownBy(() -> service.eliminar(19L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("BANCO_CONCILIADO"));

        anuladaSinNada(20L);
        conValor(20L, valor(95L, "Anulado", FECHA, null, null));
        when(gateway.findBancoMovimientoByValorMovimiento(95L))
                .thenReturn(Optional.of(new BancoData(2L, FECHA, null, FECHA)));
        assertThatThrownBy(() -> service.eliminar(20L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("ASIENTO_VALOR"));
        sinEfectos();
    }

    @Test
    void rechazaUnaOrdenConCostosAsignados() {
        anuladaSinNada(21L);
        when(gateway.tieneCostosAsignados(21L)).thenReturn(true);

        assertThatThrownBy(() -> service.eliminar(21L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("COSTOS_ASIGNADOS"));
        sinEfectos();
    }

    @Test
    void conPagosParcialesEliminaSiLaFacturaConservaLoAplicadoPorLasOtras() {
        anuladaSinNada(22L);
        when(gateway.findAplicacionesByOrden(22L)).thenReturn(List.of(aplicacion(22L, 60L, "60")));
        when(gateway.findAplicacionesByFactura(60L))
                .thenReturn(List.of(aplicacion(22L, 60L, "60"), aplicacion(23L, 60L, "40")));
        when(gateway.findMovimiento(60L)).thenReturn(Optional.of(factura(60L, "100")));
        ejerciciosAbiertos();

        service.eliminar(22L, 5L);

        verify(compraService).deleteComprobante(22L);
    }

    @Test
    void rechazaSiLaFacturaQuedariaPorDebajoDeLoQueLeAplicanLasOtrasOEnNegativo() {
        anuladaSinNada(24L);
        when(gateway.findAplicacionesByOrden(24L)).thenReturn(List.of(aplicacion(24L, 61L, "60")));
        when(gateway.findAplicacionesByFactura(61L))
                .thenReturn(List.of(aplicacion(24L, 61L, "60"), aplicacion(25L, 61L, "40")));
        when(gateway.findMovimiento(61L)).thenReturn(Optional.of(factura(61L, "60")));

        assertThatThrownBy(() -> service.eliminar(24L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("FACTURA_INCONSISTENTE"));

        anuladaSinNada(26L);
        when(gateway.findAplicacionesByOrden(26L)).thenReturn(List.of(aplicacion(26L, 62L, "60")));
        when(gateway.findAplicacionesByFactura(62L)).thenReturn(List.of(aplicacion(26L, 62L, "60")));
        when(gateway.findMovimiento(62L)).thenReturn(Optional.of(factura(62L, "-10")));
        assertThatThrownBy(() -> service.eliminar(26L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("FACTURA_INCONSISTENTE"));
        sinEfectos();
    }

    @Test
    void unaAplicacionHaciaUnaFacturaInexistenteSeRechazaComoFacturaIncoherente() {
        anuladaSinNada(44L);
        when(gateway.findAplicacionesByOrden(44L)).thenReturn(List.of(aplicacion(44L, 71L, "60")));
        when(gateway.findMovimiento(71L)).thenReturn(Optional.empty());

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
        when(gateway.findMovimiento(28L)).thenReturn(Optional.of(orden(28L, 2019, FECHA, 2)));
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "sede ajena"))
                .when(sedePort).validarGeografica(5L, 2);

        assertThatThrownBy(() -> service.eliminar(28L, 5L)).isInstanceOf(ResponseStatusException.class);
        sinEfectos();
    }

    @Test
    void laListaSoloTraeAnuladasSinRepetirYMarcaElEjercicioBloqueado() {
        MovimientoData anulada = orden(30L, 2019, FECHA, 1);
        MovimientoData vigenteSueldo = orden(31L, 2019, null, 1);
        when(sedePort.resolverGeografica(5L)).thenReturn(null);
        when(gateway.findEjercicio(2019)).thenReturn(Optional.of(new EjercicioData(2019, true)));
        when(gateway.findEliminables(2019)).thenReturn(List.of(anulada, vigenteSueldo, anulada));

        var lista = service.candidatas(2019, 5L);

        assertThat(lista).hasSize(1);
        assertThat(lista.get(0).proveedorMovimientoId()).isEqualTo(30L);
        assertThat(lista.get(0).ejercicioBloqueado()).isTrue();
    }

    @Test
    void laListaSeFiltraPorLaSedeDelUsuario() {
        when(sedePort.resolverGeografica(5L)).thenReturn(1);
        when(gateway.findEjercicio(2019)).thenReturn(Optional.of(new EjercicioData(2019, false)));
        when(gateway.findEliminables(2019)).thenReturn(List.of(orden(32L, 2019, FECHA, 1), orden(33L, 2019, FECHA, 2)));

        assertThat(service.candidatas(2019, 5L)).extracting("proveedorMovimientoId").containsExactly(32L);
    }
}
