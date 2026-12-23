package um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.application.exception.CompraFormalizacionException;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CompraFormalizacion;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CompraFormalizacionItem;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionAdjudicacionDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionItemDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionPrecioDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionProcesoDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.CotizacionProveedorDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model.PedidoItemDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.in.CreateCompraFormalizacionUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.in.GetCompraFormalizacionByIdUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.in.ListCompraFormalizacionesUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.out.CompraFormalizacionCotizacionGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.out.CompraFormalizacionRepository;
import um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.ports.out.CompraFormalizacionSecuenciaPort;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompraFormalizacionServiceTest {

    private static final long COTIZACION_ID = 1L;
    private static final long ADJUDICACION_ID = 9L;

    @Mock private CreateCompraFormalizacionUseCase createCompraFormalizacionUseCase;
    @Mock private GetCompraFormalizacionByIdUseCase getCompraFormalizacionByIdUseCase;
    @Mock private ListCompraFormalizacionesUseCase listCompraFormalizacionesUseCase;
    @Mock private CompraFormalizacionRepository compraFormalizacionRepository;
    @Mock private CompraFormalizacionSecuenciaPort compraFormalizacionSecuenciaPort;
    @Mock private CompraFormalizacionCotizacionGateway compraFormalizacionCotizacionGateway;

    private CompraFormalizacionService service;

    @BeforeEach
    void setUp() {
        service = new CompraFormalizacionService(createCompraFormalizacionUseCase,
                getCompraFormalizacionByIdUseCase, listCompraFormalizacionesUseCase, compraFormalizacionRepository,
                compraFormalizacionSecuenciaPort, compraFormalizacionCotizacionGateway);
    }

    private CotizacionAdjudicacionDatos adjudicacion(boolean adjudicada) {
        return CotizacionAdjudicacionDatos.builder()
                .compraAdjudicacionId(ADJUDICACION_ID)
                .compraCotizacionId(COTIZACION_ID)
                .compraCotizacionProveedorId(5L)
                .proveedorAdjudicadoId(7)
                .monto(new BigDecimal("28000.00"))
                .adjudicada(adjudicada)
                .build();
    }

    private CotizacionProcesoDatos proceso() {
        return CotizacionProcesoDatos.builder()
                .compraCotizacionId(COTIZACION_ID)
                .numero("SC-2026-000001")
                .ejercicioId(15)
                .fecha(LocalDateTime.of(2026, 10, 11, 9, 0))
                .items(List.of(CotizacionItemDatos.builder().compraCotizacionItemId(9L)
                        .compraPedidoItemId(100).orden(1).cantidad(new BigDecimal("3.00")).build()))
                .proveedores(List.of(CotizacionProveedorDatos.builder()
                        .compraCotizacionProveedorId(5L).proveedorId(7).moneda("ARS")
                        .condicionPago("30 días").plazoEntrega("48 horas").garantia("12 meses")
                        .items(List.of(CotizacionPrecioDatos.builder().compraCotizacionItemId(9L)
                                .precioUnitario(new BigDecimal("9000.00")).subtotal(new BigDecimal("27000.00"))
                                .marca("ACME").build()))
                        .build()))
                .build();
    }

    @Test
    void formalizarSnapshoteaCondicionesEItemsYTransiciona() {
        when(compraFormalizacionCotizacionGateway.findAdjudicacion(COTIZACION_ID))
                .thenReturn(Optional.of(adjudicacion(true)));
        when(compraFormalizacionRepository.findByCompraAdjudicacionId(ADJUDICACION_ID)).thenReturn(Optional.empty());
        when(compraFormalizacionCotizacionGateway.findById(COTIZACION_ID))
                .thenReturn(Optional.of(proceso()));
        when(compraFormalizacionCotizacionGateway.findPedidoIdsByProceso(COTIZACION_ID)).thenReturn(List.of(2));
        when(compraFormalizacionCotizacionGateway.findPedidoItems(2)).thenReturn(List.of(PedidoItemDatos.builder()
                .compraPedidoItemId(100).compraPedidoId(2).orden(1).unidad("Unidad")
                .descripcion("Notebook").especificaciones("<p>16 GB</p>").build()));
        when(compraFormalizacionSecuenciaPort.reservarNumero(15, 2026)).thenReturn(3);
        when(createCompraFormalizacionUseCase.crear(any())).thenAnswer(i -> i.getArgument(0));

        CompraFormalizacion datos = CompraFormalizacion.builder().numeroExterno("OC-EXT-1").objeto("<p>Objeto</p>").build();
        CompraFormalizacion creada = service.formalizar(COTIZACION_ID, datos, 38);

        assertThat(creada.getNumero()).isEqualTo("OC-2026-000003");
        assertThat(creada.getNumeroExterno()).isEqualTo("OC-EXT-1");
        assertThat(creada.getCompraAdjudicacionId()).isEqualTo(ADJUDICACION_ID);
        assertThat(creada.getProveedorId()).isEqualTo(7);
        assertThat(creada.getMonto()).isEqualByComparingTo("28000.00");
        assertThat(creada.getCondicionPago()).isEqualTo("30 días");
        assertThat(creada.getPlazoEntrega()).isEqualTo("48 horas");
        assertThat(creada.getGarantia()).isEqualTo("12 meses");
        assertThat(creada.getUsuarioId()).isEqualTo(38);
        assertThat(creada.getItems()).hasSize(1);
        CompraFormalizacionItem item = creada.getItems().get(0);
        assertThat(item.getOrden()).isEqualTo(1);
        assertThat(item.getCantidad()).isEqualByComparingTo("3.00");
        assertThat(item.getDescripcion()).isEqualTo("Notebook");
        assertThat(item.getEspecificaciones()).isEqualTo("<p>16 GB</p>");
        assertThat(item.getPrecioUnitario()).isEqualByComparingTo("9000.00");
        assertThat(item.getSubtotal()).isEqualByComparingTo("27000.00");
        assertThat(item.getMarca()).isEqualTo("ACME");
        verify(compraFormalizacionCotizacionGateway).formalizarCotizacion(COTIZACION_ID);
    }

    @Test
    void formalizarEsIdempotenteSiYaExisteLaOc() {
        CompraFormalizacion existente = CompraFormalizacion.builder().compraFormalizacionId(50L).build();
        when(compraFormalizacionCotizacionGateway.findAdjudicacion(COTIZACION_ID))
                .thenReturn(Optional.of(adjudicacion(true)));
        when(compraFormalizacionRepository.findByCompraAdjudicacionId(ADJUDICACION_ID))
                .thenReturn(Optional.of(existente));

        assertThat(service.formalizar(COTIZACION_ID, null, 38)).isSameAs(existente);
        verify(createCompraFormalizacionUseCase, never()).crear(any());
        verify(compraFormalizacionCotizacionGateway, never()).formalizarCotizacion(any());
    }

    @Test
    void formalizarSinAdjudicacionFalla() {
        when(compraFormalizacionCotizacionGateway.findAdjudicacion(COTIZACION_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.formalizar(COTIZACION_ID, null, 38))
                .isInstanceOf(CompraFormalizacionException.class);
    }

    @Test
    void formalizarFallaSiLaOfertaAdjudicadaNoPertenece() {
        when(compraFormalizacionCotizacionGateway.findAdjudicacion(COTIZACION_ID))
                .thenReturn(Optional.of(adjudicacion(true)));
        when(compraFormalizacionRepository.findByCompraAdjudicacionId(ADJUDICACION_ID)).thenReturn(Optional.empty());
        CotizacionProcesoDatos sinOferta = proceso();
        sinOferta.setProveedores(List.of());
        when(compraFormalizacionCotizacionGateway.findById(COTIZACION_ID))
                .thenReturn(Optional.of(sinOferta));

        assertThatThrownBy(() -> service.formalizar(COTIZACION_ID, null, 38))
                .isInstanceOf(CompraFormalizacionException.class);
    }

    @Test
    void pendientesListaSoloAdjudicadasSinOc() {
        when(compraFormalizacionCotizacionGateway.listarAdjudicadas(15))
                .thenReturn(List.of(proceso()));
        when(compraFormalizacionCotizacionGateway.findAdjudicacion(COTIZACION_ID))
                .thenReturn(Optional.of(adjudicacion(true)));
        when(compraFormalizacionRepository.existsByCompraAdjudicacionId(ADJUDICACION_ID)).thenReturn(false);
        when(compraFormalizacionCotizacionGateway.findPedidoIdsByProceso(COTIZACION_ID)).thenReturn(List.of(2));
        when(compraFormalizacionCotizacionGateway.findPedidoItems(2)).thenReturn(List.of(PedidoItemDatos.builder()
                .compraPedidoItemId(100).compraPedidoId(2).orden(1).descripcion("Notebook").build()));

        var pendientes = service.pendientes(15);

        assertThat(pendientes).hasSize(1);
        assertThat(pendientes.get(0).compraCotizacionId()).isEqualTo(COTIZACION_ID);
        assertThat(pendientes.get(0).compraAdjudicacionId()).isEqualTo(ADJUDICACION_ID);
        assertThat(pendientes.get(0).proveedorId()).isEqualTo(7);
        assertThat(pendientes.get(0).items()).hasSize(1);
    }

    @Test
    void pendientesExcluyeLasYaFormalizadas() {
        when(compraFormalizacionCotizacionGateway.listarAdjudicadas(15))
                .thenReturn(List.of(proceso()));
        when(compraFormalizacionCotizacionGateway.findAdjudicacion(COTIZACION_ID))
                .thenReturn(Optional.of(adjudicacion(true)));
        when(compraFormalizacionRepository.existsByCompraAdjudicacionId(ADJUDICACION_ID)).thenReturn(true);

        assertThat(service.pendientes(15)).isEmpty();
    }

    @Test
    void porCotizacionDevuelveLaOcDeLaAdjudicacion() {
        CompraFormalizacion oc = CompraFormalizacion.builder().compraFormalizacionId(50L).build();
        when(compraFormalizacionCotizacionGateway.findAdjudicacion(COTIZACION_ID))
                .thenReturn(Optional.of(adjudicacion(true)));
        when(compraFormalizacionRepository.findByCompraAdjudicacionId(ADJUDICACION_ID)).thenReturn(Optional.of(oc));

        assertThat(service.porCotizacion(COTIZACION_ID)).contains(oc);
    }

    @Test
    void delegaciones() {
        CompraFormalizacion oc = CompraFormalizacion.builder().compraFormalizacionId(50L).build();
        when(getCompraFormalizacionByIdUseCase.getById(50L)).thenReturn(Optional.of(oc));
        assertThat(service.getById(50L)).contains(oc);

        when(listCompraFormalizacionesUseCase.listar(any())).thenReturn(List.of(oc));
        assertThat(service.listar(new um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model
                .CompraFormalizacionCriteria(15, null, null, null))).hasSize(1);

        when(listCompraFormalizacionesUseCase.listar(any())).thenReturn(List.of(oc));
        assertThat(service.listarPorEjercicio(15)).hasSize(1);
    }
}
