package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedido;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedidoEstado;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedidoItemDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.in.*;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out.CompraPedidoCotizacionTramoGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out.CompraPedidoHistorialGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out.CompraPedidoItemGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.ports.out.CompraPedidoSecuenciaGateway;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompraPedidoServiceTest {

    @Mock private CreateCompraPedidoUseCase createCompraPedidoUseCase;
    @Mock private UpdateCompraPedidoUseCase updateCompraPedidoUseCase;
    @Mock private EnviarCompraPedidoUseCase enviarCompraPedidoUseCase;
    @Mock private AprobarCompraPedidoUseCase aprobarCompraPedidoUseCase;
    @Mock private RechazarCompraPedidoUseCase rechazarCompraPedidoUseCase;
    @Mock private DescartarCompraPedidoUseCase descartarCompraPedidoUseCase;
    @Mock private EstimarCompraPedidoUseCase estimarCompraPedidoUseCase;
    @Mock private AutorizarPresupuestoCompraPedidoUseCase autorizarPresupuestoCompraPedidoUseCase;
    @Mock private RechazarPresupuestoCompraPedidoUseCase rechazarPresupuestoCompraPedidoUseCase;
    @Mock private MarcarEnCotizacionCompraPedidoUseCase marcarEnCotizacionCompraPedidoUseCase;
    @Mock private MarcarPendienteAdjudicacionCompraPedidoUseCase marcarPendienteAdjudicacionCompraPedidoUseCase;
    @Mock private MarcarAdjudicadoCompraPedidoUseCase marcarAdjudicadoCompraPedidoUseCase;
    @Mock private MarcarFormalizadoCompraPedidoUseCase marcarFormalizadoCompraPedidoUseCase;
    @Mock private MarcarRecepcionParcialCompraPedidoUseCase marcarRecepcionParcialCompraPedidoUseCase;
    @Mock private MarcarRecepcionadoCompraPedidoUseCase marcarRecepcionadoCompraPedidoUseCase;
    @Mock private GetCompraPedidoByIdUseCase getCompraPedidoByIdUseCase;
    @Mock private GetCompraPedidoByNumeroUseCase getCompraPedidoByNumeroUseCase;
    @Mock private ListCompraPedidosUseCase listCompraPedidosUseCase;
    @Mock private CompraPedidoItemGateway compraPedidoItemGateway;
    @Mock private CompraPedidoSecuenciaGateway compraPedidoSecuenciaGateway;
    @Mock private CompraPedidoHistorialGateway compraPedidoHistorialGateway;
    @Mock private CompraPedidoCotizacionTramoGateway compraPedidoCotizacionTramoGateway;

    private CompraPedidoService service;

    @BeforeEach
    void setUp() {
        service = new CompraPedidoService(createCompraPedidoUseCase, updateCompraPedidoUseCase,
                enviarCompraPedidoUseCase, aprobarCompraPedidoUseCase, rechazarCompraPedidoUseCase,
                descartarCompraPedidoUseCase, estimarCompraPedidoUseCase,
                autorizarPresupuestoCompraPedidoUseCase, rechazarPresupuestoCompraPedidoUseCase,
                marcarEnCotizacionCompraPedidoUseCase,
                marcarPendienteAdjudicacionCompraPedidoUseCase,
                marcarAdjudicadoCompraPedidoUseCase,
                marcarFormalizadoCompraPedidoUseCase,
                marcarRecepcionParcialCompraPedidoUseCase, marcarRecepcionadoCompraPedidoUseCase,
                getCompraPedidoByIdUseCase, getCompraPedidoByNumeroUseCase,
                listCompraPedidosUseCase, compraPedidoItemGateway, compraPedidoSecuenciaGateway,
                compraPedidoHistorialGateway, compraPedidoCotizacionTramoGateway);
    }

    @Test
    void crearGrabaLaCabeceraReemplazaElDetalleYRegistraElHistorial() {
        CompraPedido datos = CompraPedido.builder().solicitanteId(1).dependenciaId(2).build();
        CompraPedido creado = CompraPedido.builder()
                .compraPedidoId(5)
                .solicitanteId(1)
                .dependenciaId(2)
                .estado(CompraPedidoEstado.BORRADOR)
                .build();
        List<CompraPedidoItemDatos> items = List.of(CompraPedidoItemDatos.builder().orden(1).build());
        when(createCompraPedidoUseCase.crear(datos)).thenReturn(creado);

        CompraPedido resultado = service.crear(datos, items);

        assertThat(resultado.getCompraPedidoId()).isEqualTo(5);
        verify(compraPedidoItemGateway).reemplazarItems(5, items);
        verify(compraPedidoHistorialGateway).registrar(5, "BORRADOR", 1, null);
    }

    @Test
    void actualizarGrabaLaCabeceraSinRegistrarHistorial() {
        CompraPedido datos = CompraPedido.builder().necesidad("x").build();
        CompraPedido actualizado = CompraPedido.builder().compraPedidoId(5).build();
        when(updateCompraPedidoUseCase.actualizar(5, datos)).thenReturn(actualizado);

        service.actualizar(5, datos, List.of());

        verify(compraPedidoItemGateway).reemplazarItems(eq(5), any());
        verifyNoInteractions(compraPedidoHistorialGateway);
    }

    @Test
    void enviarReservaElCorrelativoYFormateaElNumero() {
        CompraPedido pedido = CompraPedido.builder()
                .compraPedidoId(5)
                .ejercicioId(7)
                .estado(CompraPedidoEstado.BORRADOR)
                .fecha(LocalDateTime.of(2026, 10, 6, 9, 0))
                .build();
        CompraPedido enviado = CompraPedido.builder()
                .compraPedidoId(5)
                .estado(CompraPedidoEstado.PENDIENTE_ENVIO)
                .build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(pedido));
        when(compraPedidoSecuenciaGateway.reservarNumero(7, 2026)).thenReturn(1);
        when(enviarCompraPedidoUseCase.enviar(5, "PC-2026-000001")).thenReturn(enviado);

        service.enviar(5, 1);

        verify(compraPedidoSecuenciaGateway).reservarNumero(7, 2026);
        verify(enviarCompraPedidoUseCase).enviar(5, "PC-2026-000001");
        verify(compraPedidoHistorialGateway).registrar(5, "PENDIENTE_ENVIO", 1, null);
    }

    @Test
    void enviarUnRechazadoReutilizaElNumeroExistente() {
        CompraPedido pedido = CompraPedido.builder()
                .compraPedidoId(5)
                .numero("PC-2026-000042")
                .ejercicioId(7)
                .estado(CompraPedidoEstado.RECHAZADO)
                .fecha(LocalDateTime.of(2026, 10, 6, 9, 0))
                .build();
        CompraPedido enviado = CompraPedido.builder()
                .compraPedidoId(5)
                .numero("PC-2026-000042")
                .estado(CompraPedidoEstado.PENDIENTE_ENVIO)
                .build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(pedido));
        when(enviarCompraPedidoUseCase.enviar(5, "PC-2026-000042")).thenReturn(enviado);

        service.enviar(5, 1);

        verifyNoInteractions(compraPedidoSecuenciaGateway);
        verify(enviarCompraPedidoUseCase).enviar(5, "PC-2026-000042");
    }

    @Test
    void aprobarDelegaYRegistraElHistorial() {
        CompraPedido enviado = CompraPedido.builder()
                .compraPedidoId(5)
                .estado(CompraPedidoEstado.EN_REVISION_COMPRAS)
                .build();
        when(aprobarCompraPedidoUseCase.aprobar(5, 9)).thenReturn(enviado);

        assertThat(service.aprobar(5, 9)).isEqualTo(enviado);
        verify(compraPedidoHistorialGateway).registrar(5, "EN_REVISION_COMPRAS", 9, null);
    }

    @Test
    void rechazarDelegaYRegistraElMotivo() {
        CompraPedido rechazado = CompraPedido.builder()
                .compraPedidoId(5)
                .estado(CompraPedidoEstado.RECHAZADO)
                .build();
        when(rechazarCompraPedidoUseCase.rechazar(5, 9, "Falta cotización")).thenReturn(rechazado);

        assertThat(service.rechazar(5, 9, "Falta cotización")).isEqualTo(rechazado);
        verify(compraPedidoHistorialGateway).registrar(5, "RECHAZADO", 9, "Falta cotización");
    }

    @Test
    void descartarDelegaYRegistraElHistorial() {
        CompraPedido descartado = CompraPedido.builder()
                .compraPedidoId(5)
                .estado(CompraPedidoEstado.DESCARTADO)
                .build();
        when(descartarCompraPedidoUseCase.descartar(5, "No hace falta")).thenReturn(descartado);

        assertThat(service.descartar(5, 1, "No hace falta")).isEqualTo(descartado);
        verify(compraPedidoHistorialGateway).registrar(5, "DESCARTADO", 1, "No hace falta");
    }

    @Test
    void getByIdYGetByNumeroDeleganEnSusCasosDeUso() {
        CompraPedido pedido = CompraPedido.builder().compraPedidoId(5).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(pedido));
        when(getCompraPedidoByNumeroUseCase.getByNumero("PC-2026-000001")).thenReturn(Optional.of(pedido));

        assertThat(service.getById(5)).contains(pedido);
        assertThat(service.getByNumero("PC-2026-000001")).contains(pedido);
    }

    @Test
    void estimarDelegaYRegistraElHistorial() {
        CompraPedido pedido = CompraPedido.builder()
                .compraPedidoId(5)
                .ejercicioId(15)
                .estado(CompraPedidoEstado.EN_REVISION_COMPRAS)
                .build();
        CompraPedido estimado = CompraPedido.builder()
                .compraPedidoId(5)
                .estado(CompraPedidoEstado.PENDIENTE_AUTORIZACION_PRESUPUESTO)
                .build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(pedido));
        when(compraPedidoCotizacionTramoGateway.resolverMinimo(15, new BigDecimal("100")))
                .thenReturn(Optional.of(2));
        when(estimarCompraPedidoUseCase.estimar(5, new BigDecimal("100"), "fuente", 2)).thenReturn(estimado);

        assertThat(service.estimar(5, new BigDecimal("100"), "fuente", 1)).isEqualTo(estimado);
        verify(compraPedidoHistorialGateway).registrar(5, "PENDIENTE_AUTORIZACION_PRESUPUESTO", 1, null);
    }

    @Test
    void cotizacionesMinimasUsaElSnapshot() {
        CompraPedido pedido = CompraPedido.builder()
                .compraPedidoId(5)
                .ejercicioId(15)
                .montoEstimado(new BigDecimal("100"))
                .cantidadCotizacionesMinima(3)
                .build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(pedido));

        assertThat(service.cotizacionesMinimas(5)).isEqualTo(3);
    }

    @Test
    void cotizacionesMinimasCalculaSiNoHaySnapshot() {
        CompraPedido pedido = CompraPedido.builder()
                .compraPedidoId(5)
                .ejercicioId(15)
                .montoEstimado(new BigDecimal("100"))
                .build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(pedido));
        when(compraPedidoCotizacionTramoGateway.resolverMinimo(15, new BigDecimal("100")))
                .thenReturn(Optional.of(2));

        assertThat(service.cotizacionesMinimas(5)).isEqualTo(2);
    }

    @Test
    void marcarEnCotizacionDelegaYRegistraHistorial() {
        CompraPedido autorizado = CompraPedido.builder()
                .compraPedidoId(5)
                .estado(CompraPedidoEstado.AUTORIZADO_PRESUPUESTO)
                .build();
        CompraPedido marcado = CompraPedido.builder()
                .compraPedidoId(5)
                .estado(CompraPedidoEstado.EN_COTIZACION)
                .build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(autorizado));
        when(marcarEnCotizacionCompraPedidoUseCase.marcar(5)).thenReturn(marcado);

        assertThat(service.marcarEnCotizacion(5).getEstado()).isEqualTo(CompraPedidoEstado.EN_COTIZACION);
        verify(compraPedidoHistorialGateway).registrar(5, "EN_COTIZACION", null,
                "Incluido en un proceso de presupuesto");
    }

    @Test
    void marcarEnCotizacionEsIdempotente() {
        CompraPedido yaEnCotizacion = CompraPedido.builder()
                .compraPedidoId(5)
                .estado(CompraPedidoEstado.EN_COTIZACION)
                .build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(yaEnCotizacion));

        assertThat(service.marcarEnCotizacion(5)).isSameAs(yaEnCotizacion);
        verify(marcarEnCotizacionCompraPedidoUseCase, never()).marcar(any());
    }

    @Test
    void marcarPendienteAdjudicacionDelegaYRegistraHistorial() {
        CompraPedido enCotizacion = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.EN_COTIZACION).build();
        CompraPedido marcado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.PENDIENTE_ADJUDICACION).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(enCotizacion));
        when(marcarPendienteAdjudicacionCompraPedidoUseCase.marcar(5)).thenReturn(marcado);

        assertThat(service.marcarPendienteAdjudicacion(5).getEstado())
                .isEqualTo(CompraPedidoEstado.PENDIENTE_ADJUDICACION);
        verify(compraPedidoHistorialGateway).registrar(5, "PENDIENTE_ADJUDICACION", null,
                "Proceso de presupuesto recomendado");
    }

    @Test
    void marcarPendienteAdjudicacionNoAvanzaSiNoEstaEnCotizacion() {
        CompraPedido autorizado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.AUTORIZADO_PRESUPUESTO).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(autorizado));

        assertThat(service.marcarPendienteAdjudicacion(5)).isSameAs(autorizado);
        verify(marcarPendienteAdjudicacionCompraPedidoUseCase, never()).marcar(any());
    }

    @Test
    void marcarAdjudicadoDelegaYRegistraHistorial() {
        CompraPedido pendiente = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.PENDIENTE_ADJUDICACION).build();
        CompraPedido marcado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.ADJUDICADO).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(pendiente));
        when(marcarAdjudicadoCompraPedidoUseCase.marcar(5)).thenReturn(marcado);

        assertThat(service.marcarAdjudicado(5).getEstado()).isEqualTo(CompraPedidoEstado.ADJUDICADO);
        verify(compraPedidoHistorialGateway).registrar(5, "ADJUDICADO", null, "Presupuesto adjudicado");
    }

    @Test
    void marcarAdjudicadoEsIdempotente() {
        CompraPedido yaAdjudicado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.ADJUDICADO).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(yaAdjudicado));

        assertThat(service.marcarAdjudicado(5)).isSameAs(yaAdjudicado);
        verify(marcarAdjudicadoCompraPedidoUseCase, never()).marcar(any());
    }

    @Test
    void marcarFormalizadoDelegaYRegistraHistorial() {
        CompraPedido adjudicado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.ADJUDICADO).build();
        CompraPedido marcado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.FORMALIZADO).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(adjudicado));
        when(marcarFormalizadoCompraPedidoUseCase.marcar(5)).thenReturn(marcado);

        assertThat(service.marcarFormalizado(5).getEstado()).isEqualTo(CompraPedidoEstado.FORMALIZADO);
        verify(compraPedidoHistorialGateway).registrar(5, "FORMALIZADO", null, "Orden de Compra emitida");
    }

    @Test
    void marcarFormalizadoEsIdempotente() {
        CompraPedido yaFormalizado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.FORMALIZADO).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(yaFormalizado));

        assertThat(service.marcarFormalizado(5)).isSameAs(yaFormalizado);
        verify(marcarFormalizadoCompraPedidoUseCase, never()).marcar(any());
    }

    @Test
    void marcarFormalizadoNoAvanzaSiNoEstaAdjudicado() {
        CompraPedido pendiente = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.PENDIENTE_ADJUDICACION).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(pendiente));

        assertThat(service.marcarFormalizado(5)).isSameAs(pendiente);
        verify(marcarFormalizadoCompraPedidoUseCase, never()).marcar(any());
    }

    @Test
    void marcarRecepcionParcialDelegaYRegistraElHistorial() {
        CompraPedido formalizado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.FORMALIZADO).build();
        CompraPedido marcado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.RECEPCION_PARCIAL).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(formalizado));
        when(marcarRecepcionParcialCompraPedidoUseCase.marcar(5)).thenReturn(marcado);

        assertThat(service.marcarRecepcionParcial(5).getEstado()).isEqualTo(CompraPedidoEstado.RECEPCION_PARCIAL);
        verify(compraPedidoHistorialGateway).registrar(5, "RECEPCION_PARCIAL", null,
                "Recepción parcial registrada");
    }

    @Test
    void marcarRecepcionParcialNoRetrocedeUnPedidoRecepcionado() {
        CompraPedido recepcionado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.RECEPCIONADO).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(recepcionado));

        assertThat(service.marcarRecepcionParcial(5)).isSameAs(recepcionado);
        verify(marcarRecepcionParcialCompraPedidoUseCase, never()).marcar(any());
    }

    @Test
    void marcarRecepcionadoDelegaYRegistraElMotivo() {
        CompraPedido parcial = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.RECEPCION_PARCIAL).build();
        CompraPedido marcado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.RECEPCIONADO).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(parcial));
        when(marcarRecepcionadoCompraPedidoUseCase.marcar(5)).thenReturn(marcado);

        assertThat(service.marcarRecepcionado(5, 38, "Cierre manual").getEstado())
                .isEqualTo(CompraPedidoEstado.RECEPCIONADO);
        verify(compraPedidoHistorialGateway).registrar(5, "RECEPCIONADO", 38, "Cierre manual");
    }

    @Test
    void marcarRecepcionadoEsIdempotente() {
        CompraPedido recepcionado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.RECEPCIONADO).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(recepcionado));

        assertThat(service.marcarRecepcionado(5, 38, null)).isSameAs(recepcionado);
        verify(marcarRecepcionadoCompraPedidoUseCase, never()).marcar(any());
    }

    @Test
    void marcarRecepcionadoNoAvanzaSiNoEstaEnRecepcion() {
        CompraPedido adjudicado = CompraPedido.builder()
                .compraPedidoId(5).estado(CompraPedidoEstado.ADJUDICADO).build();
        when(getCompraPedidoByIdUseCase.getById(5)).thenReturn(Optional.of(adjudicado));

        assertThat(service.marcarRecepcionado(5, 38, null)).isSameAs(adjudicado);
        verify(marcarRecepcionadoCompraPedidoUseCase, never()).marcar(any());
    }

    @Test
    void autorizarPresupuestoDelegaYRegistraElHistorial() {
        CompraPedido autorizado = CompraPedido.builder()
                .compraPedidoId(5)
                .estado(CompraPedidoEstado.AUTORIZADO_PRESUPUESTO)
                .build();
        when(autorizarPresupuestoCompraPedidoUseCase.autorizar(5)).thenReturn(autorizado);

        assertThat(service.autorizarPresupuesto(5, 9)).isEqualTo(autorizado);
        verify(compraPedidoHistorialGateway).registrar(5, "AUTORIZADO_PRESUPUESTO", 9, null);
    }

    @Test
    void rechazarPresupuestoDelegaYRegistraElMotivo() {
        CompraPedido rechazado = CompraPedido.builder()
                .compraPedidoId(5)
                .estado(CompraPedidoEstado.RECHAZADO)
                .build();
        when(rechazarPresupuestoCompraPedidoUseCase.rechazar(5, "fuera de política")).thenReturn(rechazado);

        assertThat(service.rechazarPresupuesto(5, 9, "fuera de política")).isEqualTo(rechazado);
        verify(compraPedidoHistorialGateway).registrar(5, "RECHAZADO", 9, "fuera de política");
    }

}
