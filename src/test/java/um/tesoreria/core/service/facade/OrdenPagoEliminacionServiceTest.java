package um.tesoreria.core.service.facade;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.exception.EjercicioException;
import um.tesoreria.core.exception.OrdenPagoNoEliminableException;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.service.ProveedorMovimientoService;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.kotlin.model.Ejercicio;
import um.tesoreria.core.kotlin.model.ProveedorValor;
import um.tesoreria.core.kotlin.model.ValorMovimiento;
import um.tesoreria.core.service.EjercicioService;
import um.tesoreria.core.service.ProveedorValorService;
import um.tesoreria.core.service.ValorMovimientoService;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdenPagoEliminacionServiceTest {

    private static final OffsetDateTime FECHA = OffsetDateTime.of(2019, 5, 10, 0, 0, 0, 0, ZoneOffset.UTC);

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
    private SedeAccessValidator sedeAccessValidator;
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

    private static Ejercicio ejercicio(int id, int bloqueado) {
        Ejercicio ejercicio = new Ejercicio();
        ejercicio.setEjercicioId(id);
        ejercicio.setBloqueado((byte) bloqueado);
        return ejercicio;
    }

    private void ejerciciosAbiertos() {
        when(ejercicioService.findByEjercicioId(2019)).thenReturn(ejercicio(2019, 0));
        when(ejercicioService.findByFecha(any())).thenReturn(ejercicio(2019, 0));
    }

    @Test
    void eliminaUnaOrdenAnuladaDeUnEjercicioAbiertoConLaCascadaExistente() {
        ProveedorMovimiento anulada = orden(7L, 2019, FECHA, 1);
        when(proveedorMovimientoService.findByProveedorMovimientoId(7L)).thenReturn(anulada);
        when(proveedorMovimientoService.findAllEliminables(2019)).thenReturn(List.of(anulada));
        when(proveedorValorService.findAllByProveedorMovimientoId(7L)).thenReturn(List.of());
        ejerciciosAbiertos();

        var eliminada = service.eliminar(7L, 5L);

        assertThat(eliminada.proveedorMovimientoId()).isEqualTo(7L);
        assertThat(eliminada.motivo()).isEqualTo("ANULADA");
        verify(sedeAccessValidator).validarGeografica(5L, 1);
        verify(compraService).deleteComprobante(7L);
    }

    @Test
    void rechazaUnaOrdenVigenteQueNoEsCandidata() {
        ProveedorMovimiento vigente = orden(8L, 2019, null, 1);
        when(proveedorMovimientoService.findByProveedorMovimientoId(8L)).thenReturn(vigente);
        when(proveedorMovimientoService.findAllEliminables(2019)).thenReturn(List.of());

        assertThatThrownBy(() -> service.eliminar(8L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("NO_ELIMINABLE"));
        verify(compraService, never()).deleteComprobante(any());
    }

    @Test
    void rechazaLoQueNoEsUnaOrdenDePago() {
        ProveedorMovimiento factura = orden(9L, 2019, FECHA, 1);
        factura.setComprobanteId(1);
        when(proveedorMovimientoService.findByProveedorMovimientoId(9L)).thenReturn(factura);

        assertThatThrownBy(() -> service.eliminar(9L, 5L)).isInstanceOf(OrdenPagoNoEliminableException.class);
        verify(compraService, never()).deleteComprobante(any());
    }

    @Test
    void rechazaUnEjercicioBloqueadoSinBorrarNada() {
        ProveedorMovimiento anulada = orden(10L, 2019, FECHA, 1);
        when(proveedorMovimientoService.findByProveedorMovimientoId(10L)).thenReturn(anulada);
        when(proveedorMovimientoService.findAllEliminables(2019)).thenReturn(List.of(anulada));
        when(proveedorValorService.findAllByProveedorMovimientoId(10L)).thenReturn(List.of());
        when(ejercicioService.findByEjercicioId(2019)).thenReturn(ejercicio(2019, 1));
        when(ejercicioService.findByFecha(any())).thenReturn(ejercicio(2019, 1));

        assertThatThrownBy(() -> service.eliminar(10L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class, e -> {
                    assertThat(e.getCodigo()).isEqualTo("EJERCICIO_BLOQUEADO");
                    assertThat(e.getMessage()).contains("2019");
                });
        verify(compraService, never()).deleteComprobante(any());
    }

    @Test
    void rechazaSiUnAsientoDeUnValorCaeEnUnEjercicioBloqueado() {
        ProveedorMovimiento anulada = orden(11L, 2019, FECHA, 1);
        OffsetDateTime fechaValor = OffsetDateTime.of(2018, 12, 20, 0, 0, 0, 0, ZoneOffset.UTC);
        ProveedorValor pv = new ProveedorValor();
        pv.setValorMovimientoId(55L);
        ValorMovimiento valor = new ValorMovimiento();
        valor.setFechaContable(fechaValor);
        when(proveedorMovimientoService.findByProveedorMovimientoId(11L)).thenReturn(anulada);
        when(proveedorMovimientoService.findAllEliminables(2019)).thenReturn(List.of(anulada));
        when(proveedorValorService.findAllByProveedorMovimientoId(11L)).thenReturn(List.of(pv));
        when(valorMovimientoService.findByValorMovimientoId(55L)).thenReturn(valor);
        when(ejercicioService.findByEjercicioId(2019)).thenReturn(ejercicio(2019, 0));
        when(ejercicioService.findByFecha(FECHA)).thenReturn(ejercicio(2019, 0));
        when(ejercicioService.findByFecha(fechaValor)).thenReturn(ejercicio(2018, 1));

        assertThatThrownBy(() -> service.eliminar(11L, 5L))
                .isInstanceOfSatisfying(OrdenPagoNoEliminableException.class, e -> {
                    assertThat(e.getCodigo()).isEqualTo("EJERCICIO_BLOQUEADO");
                    assertThat(e.getMessage()).contains("2018");
                });
        verify(compraService, never()).deleteComprobante(any());
    }

    @Test
    void rechazaUnaFechaSinEjercicio() {
        ProveedorMovimiento anulada = orden(12L, 2019, FECHA, 1);
        when(proveedorMovimientoService.findByProveedorMovimientoId(12L)).thenReturn(anulada);
        when(proveedorMovimientoService.findAllEliminables(2019)).thenReturn(List.of(anulada));
        when(proveedorValorService.findAllByProveedorMovimientoId(12L)).thenReturn(List.of());
        when(ejercicioService.findByEjercicioId(2019)).thenReturn(ejercicio(2019, 0));
        when(ejercicioService.findByFecha(any())).thenThrow(new EjercicioException(FECHA));

        assertThatThrownBy(() -> service.eliminar(12L, 5L)).isInstanceOf(OrdenPagoNoEliminableException.class);
        verify(compraService, never()).deleteComprobante(any());
    }

    @Test
    void rechazaUnaOrdenDeOtroEjercicioEnElBorradoMasivo() {
        ProveedorMovimiento anulada = orden(13L, 2018, FECHA, 1);
        when(proveedorMovimientoService.findByProveedorMovimientoId(13L)).thenReturn(anulada);

        assertThatThrownBy(() -> service.eliminar(13L, 5L, 2019))
                .isInstanceOf(OrdenPagoNoEliminableException.class);
        verify(compraService, never()).deleteComprobante(any());
    }

    @Test
    void unaSedeNoEliminaOrdenesDeOtraSede() {
        ProveedorMovimiento anulada = orden(14L, 2019, FECHA, 2);
        when(proveedorMovimientoService.findByProveedorMovimientoId(14L)).thenReturn(anulada);
        when(sedeAccessValidator.validarGeografica(5L, 2))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede operar sobre otra sede"));

        assertThatThrownBy(() -> service.eliminar(14L, 5L)).isInstanceOf(ResponseStatusException.class);
        verify(compraService, never()).deleteComprobante(any());
    }

    @Test
    void laListaDeCandidatasSeAcotaALaSedeDelUsuarioYMarcaElMotivo() {
        ProveedorMovimiento anulada = orden(20L, 2019, FECHA, 1);
        ProveedorMovimiento sueldo = orden(21L, 2019, null, 1);
        ProveedorMovimiento otraSede = orden(22L, 2019, FECHA, 2);
        when(sedeAccessValidator.resolverGeografica(5L, null)).thenReturn(1);
        when(ejercicioService.findByEjercicioId(2019)).thenReturn(ejercicio(2019, 1));
        when(proveedorMovimientoService.findAllEliminables(2019)).thenReturn(List.of(anulada, sueldo, otraSede));

        var candidatas = service.candidatas(2019, 5L);

        assertThat(candidatas).extracting(c -> c.proveedorMovimientoId()).containsExactly(21L, 20L);
        assertThat(candidatas).extracting(c -> c.motivo()).containsExactly("SUELDO_PENDIENTE", "ANULADA");
        assertThat(candidatas).allMatch(c -> c.ejercicioBloqueado());
    }
}
