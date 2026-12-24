package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaArancelTipo;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaClaseChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDomicilio;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaGeografica;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaLectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaProducto;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaSeriePersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaTipoChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateTotalCuotasActivasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateTotalCuotasPagadasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaEscalarUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateChequeraCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.model.ChequeraTotal;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.FindByUniqueChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.UpdateChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.producto.domain.model.Producto;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.GetAllProductosUseCase;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.model.TipoPago;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.ports.in.GetAllTipoPagoUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChequeraPagoReferenciaGatewayAdapterTest {

    private final GetAllTipoPagoUseCase getAllTipoPagoUseCase = mock(GetAllTipoPagoUseCase.class);
    private final GetAllProductosUseCase getAllProductosUseCase = mock(GetAllProductosUseCase.class);
    private final GetChequeraCuotaEscalarUseCase getChequeraCuotaEscalarUseCase = mock(GetChequeraCuotaEscalarUseCase.class);
    private final GetChequeraCuotaByIdUseCase getChequeraCuotaByIdUseCase = mock(GetChequeraCuotaByIdUseCase.class);
    private final GetChequeraCuotaByUniqueUseCase getChequeraCuotaByUniqueUseCase = mock(GetChequeraCuotaByUniqueUseCase.class);
    private final UpdateChequeraCuotaUseCase updateChequeraCuotaUseCase = mock(UpdateChequeraCuotaUseCase.class);
    private final CalculateTotalCuotasActivasUseCase calculateTotalCuotasActivasUseCase = mock(CalculateTotalCuotasActivasUseCase.class);
    private final CalculateTotalCuotasPagadasUseCase calculateTotalCuotasPagadasUseCase = mock(CalculateTotalCuotasPagadasUseCase.class);
    private final FindByUniqueChequeraTotalUseCase findByUniqueChequeraTotalUseCase = mock(FindByUniqueChequeraTotalUseCase.class);
    private final UpdateChequeraTotalUseCase updateChequeraTotalUseCase = mock(UpdateChequeraTotalUseCase.class);

    private final ChequeraPagoReferenciaGatewayAdapter adapter = new ChequeraPagoReferenciaGatewayAdapter(
            getAllTipoPagoUseCase, getAllProductosUseCase, getChequeraCuotaEscalarUseCase,
            getChequeraCuotaByIdUseCase, getChequeraCuotaByUniqueUseCase, updateChequeraCuotaUseCase,
            calculateTotalCuotasActivasUseCase, calculateTotalCuotasPagadasUseCase,
            findByUniqueChequeraTotalUseCase, updateChequeraTotalUseCase);

    @Test
    void mapeaLosCatalogosDeTipoPagoYProducto() {
        when(getAllTipoPagoUseCase.getAllTipoPago()).thenReturn(List.of(
                TipoPago.builder().tipoPagoId(18).nombre("MercadoPago").build()));
        when(getAllProductosUseCase.getAllProductos()).thenReturn(List.of(
                Producto.builder().productoId(2).nombre("Matrícula").build()));

        assertThat(adapter.findAllTiposPago().get(18).getTipoPagoId()).isEqualTo(18);
        assertThat(adapter.findAllTiposPago().get(18).getNombre()).isEqualTo("MercadoPago");
        assertThat(adapter.findAllProductos().get(2).getProductoId()).isEqualTo(2);
        assertThat(adapter.findAllProductos().get(2).getNombre()).isEqualTo("Matrícula");
    }

    @Test
    void mapeaLaCuotaEscalarYEnLoteSinAsociaciones() {
        var cuota = ChequeraCuota.builder().chequeraCuotaId(9L).chequeraId(8L).facultadId(14)
                .tipoChequeraId(38).chequeraSerieId(5L).productoId(2).alternativaId(1).cuotaId(3)
                .mes(4).anho(2026).vencimiento1(OffsetDateTime.parse("2026-04-01T00:00:00Z"))
                .importe1(BigDecimal.TEN).importe2(BigDecimal.ONE).importe3(BigDecimal.ZERO)
                .pagado((byte) 1).baja((byte) 0).manual((byte) 0).compensada((byte) 0).tramoId(2).build();
        when(getChequeraCuotaEscalarUseCase.getById(9L)).thenReturn(Optional.of(cuota));
        when(getChequeraCuotaEscalarUseCase.getByIds(List.of(9L))).thenReturn(List.of(cuota));

        var escalar = adapter.findCuotaEscalarById(9L).orElseThrow();
        assertThat(escalar.getChequeraCuotaId()).isEqualTo(9L);
        assertThat(escalar.getChequeraSerieId()).isEqualTo(5L);
        assertThat(escalar.getPagado()).isEqualTo((byte) 1);
        assertThat(escalar.getFacultad()).isNull();
        assertThat(escalar.getChequeraSerie()).isNull();

        var enLote = adapter.findCuotasEscalaresByIds(List.of(9L));
        assertThat(enLote).containsKey(9L);
        assertThat(enLote.get(9L).getChequeraCuotaId()).isEqualTo(9L);
        assertThat(enLote.get(9L).getChequeraSerieId()).isEqualTo(5L);
    }

    @Test
    void mapeaLaCuotaEnriquecidaConElGrafoAnidado() {
        var cuota = cuotaEnriquecida();
        when(getChequeraCuotaByIdUseCase.getChequeraCuotaById(9L)).thenReturn(Optional.of(cuota));

        var enriched = adapter.findCuotaEnriquecidaById(9L).orElseThrow();

        assertThat(enriched.getChequeraCuotaId()).isEqualTo(9L);
        assertThat(enriched.getFacultad().getNombre()).isEqualTo("Facultad");
        assertThat(enriched.getProducto().getNombre()).isEqualTo("Matrícula");
        assertThat(enriched.getTipoChequera().getNombre()).isEqualTo("Tipo");
        assertThat(enriched.getTipoChequera().getGeografica().getNombre()).isEqualTo("Sede");
        assertThat(enriched.getTipoChequera().getClaseChequera().getNombre()).isEqualTo("Clase");
        assertThat(enriched.getChequeraSerie().getArancelTipo().getDescripcion()).isEqualTo("Arancel");
        assertThat(enriched.getChequeraSerie().getDomicilio().getEmailPersonal()).isEqualTo("p@example.com");
        assertThat(enriched.getChequeraSerie().getPersona().getApellido()).isEqualTo("Pérez");
        assertThat(enriched.getChequeraSerie().getPersonaKey()).isEqualTo("111.1");
        assertThat(enriched.getChequeraSerie().getFacultadKey()).isEqualTo("14.37.1.111.1");
    }

    @Test
    void actualizaLaCuotaPagadaYPersisteElCambio() {
        var cuota = ChequeraCuota.builder().chequeraCuotaId(9L).pagado((byte) 0).build();
        when(getChequeraCuotaByUniqueUseCase.getChequeraCuotaByUnique(14, 38, 5L, 2, 1, 3))
                .thenReturn(Optional.of(cuota));

        adapter.actualizarCuotaPagada(14, 38, 5L, 2, 1, 3, true);

        assertThat(cuota.getPagado()).isEqualTo((byte) 1);
        verify(updateChequeraCuotaUseCase).update(cuota, 9L);
    }

    @Test
    void recalculaElTotalCuandoExisteYNoActualizaSiFalta() {
        when(findByUniqueChequeraTotalUseCase.findByUnique(14, 38, 5L, 2)).thenReturn(Optional.empty());

        assertThat(adapter.actualizarTotal(14, 38, 5L, 2, 1)).isFalse();
        verify(updateChequeraTotalUseCase, never()).update(any(), any());

        var total = ChequeraTotal.builder().chequeraTotalId(7L).facultadId(14).tipoChequeraId(38)
                .chequeraSerieId(5L).productoId(2).build();
        when(findByUniqueChequeraTotalUseCase.findByUnique(14, 38, 5L, 2)).thenReturn(Optional.of(total));
        when(calculateTotalCuotasActivasUseCase.calculateTotalCuotasActivas(14, 38, 5L, 2, 1))
                .thenReturn(new BigDecimal("100"));
        when(calculateTotalCuotasPagadasUseCase.calculateTotalCuotasPagadas(14, 38, 5L, 2, 1))
                .thenReturn(new BigDecimal("40"));

        assertThat(adapter.actualizarTotal(14, 38, 5L, 2, 1)).isTrue();
        assertThat(total.getTotal()).isEqualByComparingTo("100");
        assertThat(total.getPagado()).isEqualByComparingTo("40");
        verify(updateChequeraTotalUseCase).update(total, 7L);
    }

    @Test
    void buscaLaCuotaPorClaveUnica() {
        var cuota = ChequeraCuota.builder().chequeraCuotaId(9L).chequeraId(8L).build();
        when(getChequeraCuotaByUniqueUseCase.getChequeraCuotaByUnique(14, 38, 5L, 2, 1, 3))
                .thenReturn(Optional.of(cuota));

        assertThat(adapter.findCuotaByUnique(14, 38, 5L, 2, 1, 3)).get()
                .extracting(um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuota::getChequeraCuotaId)
                .isEqualTo(9L);
    }

    private ChequeraCuota cuotaEnriquecida() {
        var geo = ChequeraCuotaGeografica.builder().geograficaId(1).nombre("Sede").sinChequera((byte) 0).build();
        var clase = ChequeraCuotaClaseChequera.builder().claseChequeraId(1).nombre("Clase").build();
        var tipo = ChequeraCuotaTipoChequera.builder().tipoChequeraId(38).nombre("Tipo").geograficaId(1)
                .claseChequeraId(1).geografica(geo).claseChequera(clase).build();
        var facultad = ChequeraCuotaFacultad.builder().facultadId(14).nombre("Facultad").build();
        var producto = ChequeraCuotaProducto.builder().productoId(2).nombre("Matrícula").build();
        var serie = ChequeraCuotaChequeraSerie.builder().chequeraId(8L).facultadId(14).tipoChequeraId(38)
                .chequeraSerieId(5L).personaId(new BigDecimal("111")).documentoId(1).lectivoId(37)
                .geograficaId(1).facultad(facultad).geografica(geo)
                .tipoChequera(ChequeraCuotaTipoChequera.builder().tipoChequeraId(38).nombre("Tipo")
                        .geografica(geo).claseChequera(clase).build())
                .arancelTipo(ChequeraCuotaArancelTipo.builder().arancelTipoId(1).descripcion("Arancel").build())
                .domicilio(ChequeraCuotaDomicilio.builder().domicilioId(1L).emailPersonal("p@example.com").build())
                .lectivo(ChequeraCuotaLectivo.builder().lectivoId(37).nombre("2026").build())
                .persona(ChequeraCuotaSeriePersona.builder().uniqueId(1L).personaId(new BigDecimal("111"))
                        .documentoId(1).apellido("Pérez").nombre("Ana").build())
                .build();
        return ChequeraCuota.builder().chequeraCuotaId(9L).chequeraId(8L).facultadId(14).tipoChequeraId(38)
                .chequeraSerieId(5L).productoId(2).alternativaId(1).cuotaId(3).mes(4).anho(2026)
                .pagado((byte) 1).baja((byte) 0).manual((byte) 0).compensada((byte) 0).tramoId(0)
                .facultad(facultad).tipoChequera(tipo).producto(producto).chequeraSerie(serie).build();
    }

}
