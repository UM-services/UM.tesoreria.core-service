package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.context.annotation.Import;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.OrdenPagoNoEliminableException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.OrdenPagoNoEncontradaException;
import um.tesoreria.core.hexagonal.compras.compra.application.service.OrdenPagoEliminacionService;
import um.tesoreria.core.hexagonal.compras.compra.domain.model.OrdenPagoEliminable;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.mapper.OrdenPagoEliminableDtoMapper;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@WebMvcTest(OrdenPagoEliminacionController.class)
@Import(OrdenPagoEliminableDtoMapper.class)
class OrdenPagoEliminacionControllerTest {

    private static final String BASE = "/api/tesoreria/core/pagos/ordenPago/eliminables";

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private OrdenPagoEliminacionService service;

    private static OrdenPagoEliminable candidata(Long id) {
        return new OrdenPagoEliminable(id, 2019, id, null, "Proveedor", "Concepto", BigDecimal.TEN, null, "ANULADA", 1, false);
    }

    @Test
    void listaLasCandidatasDelEjercicio() {
        when(service.candidatas(2019, 5L)).thenReturn(List.of(candidata(7L)));

        mockMvc.get().uri(BASE + "/2019").header("X-User-Id", "5")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$[0].proveedorMovimientoId").isEqualTo(7);
        mockMvc.get().uri(BASE + "/2019").header("X-User-Id", "5")
                .assertThat().bodyJson().extractingPath("$[0].ejercicioBloqueado").isEqualTo(false);
    }

    @Test
    void eliminaUnaOrden() {
        when(service.eliminar(7L, 5L)).thenReturn(candidata(7L));

        mockMvc.delete().uri(BASE + "/7").header("X-User-Id", "5")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.motivo").isEqualTo("ANULADA");
    }

    @Test
    void unaOrdenNoEliminableDevuelve409ConSuCodigo() {
        doThrow(new OrdenPagoNoEliminableException("EJERCICIO_BLOQUEADO", "El ejercicio 2019 está bloqueado"))
                .when(service).eliminar(7L, 5L);

        mockMvc.delete().uri(BASE + "/7").header("X-User-Id", "5")
                .assertThat().hasStatus(409)
                .bodyJson().extractingPath("$.error").isEqualTo("EJERCICIO_BLOQUEADO");
    }

    @Test
    void unaOrdenInexistenteDevuelve404() {
        doThrow(new OrdenPagoNoEncontradaException(7L)).when(service).eliminar(7L, 5L);

        mockMvc.delete().uri(BASE + "/7").header("X-User-Id", "5").assertThat().hasStatus(404);
    }

    @Test
    void unaSedeAjenaDevuelve403() {
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "No puede operar sobre otra sede"))
                .when(service).eliminar(7L, 5L);

        mockMvc.delete().uri(BASE + "/7").header("X-User-Id", "5").assertThat().hasStatus(403);
    }

    @Test
    void unaViolacionDeIntegridadDevuelve409Generico() {
        doThrow(new DataIntegrityViolationException("fk valores_ibfk_3")).when(service).eliminar(7L, 5L);

        mockMvc.delete().uri(BASE + "/7").header("X-User-Id", "5")
                .assertThat().hasStatus(409)
                .bodyJson().extractingPath("$.error").isEqualTo("CONFLICTO_INTEGRIDAD");
    }

    @Test
    void elBorradoMasivoInformaLaViolacionDeIntegridadYSigue() {
        doThrow(new DataIntegrityViolationException("fk valores_ibfk_3")).when(service).eliminar(7L, 5L, 2019);
        when(service.eliminar(9L, 5L, 2019)).thenReturn(candidata(9L));

        var respuesta = mockMvc.post().uri(BASE + "/2019/eliminar").header("X-User-Id", "5")
                .contentType("application/json").content("{\"proveedorMovimientoIds\":[7,9]}")
                .assertThat().hasStatusOk();
        respuesta.bodyJson().extractingPath("$.rechazadas[0].codigo").isEqualTo("CONFLICTO_INTEGRIDAD");
        respuesta.bodyJson().extractingPath("$.eliminadas.length()").isEqualTo(1);
    }

    @Test
    void unConflictoDeConcurrenciaDevuelve409YEnElMasivoQuedaRechazada() {
        doThrow(new CannotAcquireLockException("lock wait timeout")).when(service).eliminar(7L, 5L);
        doThrow(new CannotAcquireLockException("lock wait timeout")).when(service).eliminar(7L, 5L, 2019);

        mockMvc.delete().uri(BASE + "/7").header("X-User-Id", "5")
                .assertThat().hasStatus(409)
                .bodyJson().extractingPath("$.error").isEqualTo("CONFLICTO_CONCURRENCIA");
        mockMvc.post().uri(BASE + "/2019/eliminar").header("X-User-Id", "5")
                .contentType("application/json").content("{\"proveedorMovimientoIds\":[7]}")
                .assertThat().hasStatusOk()
                .bodyJson().extractingPath("$.rechazadas[0].codigo").isEqualTo("CONFLICTO_CONCURRENCIA");
    }

    @Test
    void unaOrdenYaEliminadaSeInformaEnEspanolSinDatosInternosEnIndividualYMasivo() {
        doThrow(new OrdenPagoNoEncontradaException(7L)).when(service).eliminar(7L, 5L);
        doThrow(new OrdenPagoNoEncontradaException(7L)).when(service).eliminar(7L, 5L, 2019);

        var masivo = mockMvc.post().uri(BASE + "/2019/eliminar").header("X-User-Id", "5")
                .contentType("application/json").content("{\"proveedorMovimientoIds\":[7]}")
                .assertThat().hasStatusOk();
        masivo.bodyJson().extractingPath("$.rechazadas[0].codigo").isEqualTo("NO_ENCONTRADA");
        masivo.bodyJson().extractingPath("$.rechazadas[0].mensaje")
                .isEqualTo("La orden de pago no existe o ya fue eliminada");
        mockMvc.delete().uri(BASE + "/7").header("X-User-Id", "5")
                .assertThat().hasStatus(404)
                .bodyText().doesNotContain("Cannot find");
    }

    @Test
    void elBorradoMasivoRechazaIdsNulosYLotesDemasiadoGrandes() {
        mockMvc.post().uri(BASE + "/2019/eliminar").header("X-User-Id", "5")
                .contentType("application/json").content("{\"proveedorMovimientoIds\":[7,null]}")
                .assertThat().hasStatus(422);
        String ids = java.util.stream.IntStream.rangeClosed(1, 201).mapToObj(String::valueOf)
                .collect(java.util.stream.Collectors.joining(","));
        mockMvc.post().uri(BASE + "/2019/eliminar").header("X-User-Id", "5")
                .contentType("application/json").content("{\"proveedorMovimientoIds\":[" + ids + "]}")
                .assertThat().hasStatus(422);
        verifyNoInteractions(service);
    }

    @Test
    void elBorradoMasivoSigueConLasDemasCuandoUnaSeRechaza() {
        when(service.eliminar(7L, 5L, 2019)).thenReturn(candidata(7L));
        doThrow(new OrdenPagoNoEliminableException("EJERCICIO_BLOQUEADO", "bloqueado"))
                .when(service).eliminar(8L, 5L, 2019);
        when(service.eliminar(9L, 5L, 2019)).thenReturn(candidata(9L));

        var respuesta = mockMvc.post().uri(BASE + "/2019/eliminar").header("X-User-Id", "5")
                .contentType("application/json").content("{\"proveedorMovimientoIds\":[7,8,9,7]}")
                .assertThat().hasStatusOk();
        respuesta.bodyJson().extractingPath("$.eliminadas.length()").isEqualTo(2);
        respuesta.bodyJson().extractingPath("$.rechazadas[0].proveedorMovimientoId").isEqualTo(8);
        respuesta.bodyJson().extractingPath("$.rechazadas[0].codigo").isEqualTo("EJERCICIO_BLOQUEADO");
        verify(service).eliminar(9L, 5L, 2019);
    }

    @Test
    void elBorradoMasivoExigeLasOrdenesAEliminar() {
        mockMvc.post().uri(BASE + "/2019/eliminar").header("X-User-Id", "5")
                .contentType("application/json").content("{\"proveedorMovimientoIds\":[]}")
                .assertThat().hasStatus(422);
    }

    @Test
    void cadaEndpointExigeLaClaveDeEliminacionYNoAdmiteTokensDeServicio() {
        List<Method> handlers = Arrays.stream(OrdenPagoEliminacionController.class.getDeclaredMethods())
                .filter(m -> m.isAnnotationPresent(GetMapping.class) || m.isAnnotationPresent(DeleteMapping.class)
                        || m.isAnnotationPresent(PostMapping.class))
                .toList();

        assertThat(handlers).hasSize(3);
        assertThat(handlers).allSatisfy(m -> {
            RequierePermiso permiso = m.getAnnotation(RequierePermiso.class);
            assertThat(permiso).as(m.getName()).isNotNull();
            assertThat(permiso.value()).isEqualTo("pagos.orden_pago.eliminar");
            assertThat(permiso.permitirServicio()).as(m.getName()).isFalse();
        });
    }
}
