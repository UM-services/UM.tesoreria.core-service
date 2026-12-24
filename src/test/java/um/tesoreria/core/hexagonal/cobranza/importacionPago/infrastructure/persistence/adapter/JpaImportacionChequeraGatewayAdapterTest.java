package um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllCuotasByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateChequeraCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CreateChequeraPagoImportacionUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.DeletePagosByArchivoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByArchivoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetChequeraPagoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetNextOrdenUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.MarcarPagoCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.UpdateChequeraPagoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.CuotaImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.PagoImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.SerieImportacion;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaImportacionChequeraGatewayAdapterTest {

    @Mock
    private GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    @Mock
    private FindAllCuotasByChequeraUseCase findCuotasByChequeraUseCase;
    @Mock
    private GetChequeraCuotaByUniqueUseCase getChequeraCuotaByUniqueUseCase;
    @Mock
    private GetChequeraCuotaByIdUseCase getChequeraCuotaByIdUseCase;
    @Mock
    private UpdateChequeraCuotaUseCase updateChequeraCuotaUseCase;
    @Mock
    private FindPagosByArchivoUseCase findPagosByArchivoUseCase;
    @Mock
    private DeletePagosByArchivoUseCase deletePagosByArchivoUseCase;
    @Mock
    private CreateChequeraPagoImportacionUseCase createChequeraPagoImportacionUseCase;
    @Mock
    private FindPagosByCuotaUseCase findPagosByCuotaUseCase;
    @Mock
    private GetChequeraPagoByIdUseCase getChequeraPagoByIdUseCase;
    @Mock
    private UpdateChequeraPagoUseCase updateChequeraPagoUseCase;
    @Mock
    private GetNextOrdenUseCase getNextOrdenUseCase;
    @Mock
    private MarcarPagoCuotaUseCase marcarPagoCuotaUseCase;

    @InjectMocks
    private JpaImportacionChequeraGatewayAdapter adapter;

    @Test
    void findSerieByUniqueMapeaNombresYPersona() {
        when(getChequeraSerieByUniqueUseCase.getByUnique(6, 2, 123L)).thenReturn(Optional.of(
                ChequeraSerie.builder()
                        .alternativaId(1)
                        .facultad(um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model
                                .ChequeraSerieFacultad.builder().nombre("Facultad").build())
                        .tipoChequera(um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model
                                .ChequeraSerieTipoChequera.builder().nombre("Tipo").build())
                        .geografica(um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model
                                .ChequeraSerieGeografica.builder().nombre("Sede").build())
                        .persona(um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model
                                .ChequeraSeriePersona.builder().apellido("Perez").nombre("Ana").build())
                        .build()));

        SerieImportacion serie = adapter.findSerieByUnique(6, 2, 123L).orElseThrow();

        assertThat(serie.alternativaId()).isEqualTo(1);
        assertThat(serie.facultadNombre()).isEqualTo("Facultad");
        assertThat(serie.tipoChequeraNombre()).isEqualTo("Tipo");
        assertThat(serie.geograficaNombre()).isEqualTo("Sede");
        assertThat(serie.personaNombre()).isEqualTo("Perez, Ana");
    }

    @Test
    void cuotasMapeanCamposYProducto() {
        ChequeraCuota cuota = ChequeraCuota.builder()
                .chequeraCuotaId(99L)
                .facultadId(6)
                .tipoChequeraId(2)
                .chequeraSerieId(123L)
                .productoId(1)
                .alternativaId(1)
                .cuotaId(2)
                .mes(3)
                .anho(2026)
                .vencimiento1(OffsetDateTime.parse("2026-03-15T00:00:00Z"))
                .importe1(new BigDecimal("123.45"))
                .importe2(new BigDecimal("130.00"))
                .importe3(new BigDecimal("140.00"))
                .producto(um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model
                        .ChequeraCuotaProducto.builder().nombre("Arancel").build())
                .build();
        when(findCuotasByChequeraUseCase.findAllByChequera(6, 2, 123L)).thenReturn(List.of(cuota));
        when(getChequeraCuotaByUniqueUseCase.getChequeraCuotaByUnique(6, 2, 123L, 1, 1, 2))
                .thenReturn(Optional.of(cuota));

        List<CuotaImportacion> cuotas = adapter.findCuotasByChequera(6, 2, 123L);
        CuotaImportacion unica = adapter.findCuotaByUnique(6, 2, 123L, 1, 1, 2).orElseThrow();

        assertThat(cuotas).containsExactly(unica);
        assertThat(unica.chequeraCuotaId()).isEqualTo(99L);
        assertThat(unica.importe1()).isEqualByComparingTo("123.45");
        assertThat(unica.productoNombre()).isEqualTo("Arancel");
        assertThat(unica.vencimiento1()).isEqualTo(OffsetDateTime.parse("2026-03-15T00:00:00Z"));
    }

    @Test
    void actualizarImporte1CuotaActualizaLaCuotaPorId() {
        ChequeraCuota cuota = ChequeraCuota.builder().chequeraCuotaId(99L).importe1(new BigDecimal("123.45")).build();
        when(getChequeraCuotaByIdUseCase.getChequeraCuotaById(99L)).thenReturn(Optional.of(cuota));

        adapter.actualizarImporte1Cuota(99L, new BigDecimal("100.00"));

        assertThat(cuota.getImporte1()).isEqualByComparingTo("100.00");
        verify(updateChequeraCuotaUseCase).update(cuota, 99L);
    }

    @Test
    void pagosMapeanYActualizanAcreditacion() {
        ChequeraPago pago = ChequeraPago.builder()
                .chequeraPagoId(5L)
                .facultadId(6)
                .tipoChequeraId(2)
                .chequeraSerieId(123L)
                .productoId(1)
                .alternativaId(1)
                .cuotaId(2)
                .fecha(OffsetDateTime.parse("2026-03-15T00:00:00Z"))
                .verificador(7)
                .importe(new BigDecimal("123.45"))
                .archivo("rapipago.txt")
                .build();
        when(findPagosByArchivoUseCase.findPagosByArchivo("rapipago.txt")).thenReturn(List.of(pago));
        when(findPagosByCuotaUseCase.findPagosByCuota(6, 2, 123L, 1, 1, 2)).thenReturn(List.of(pago));

        PagoImportacion porArchivo = adapter.findPagosByArchivo("rapipago.txt").get(0);
        PagoImportacion porCuota = adapter.findPagosByCuota(6, 2, 123L, 1, 1, 2).get(0);

        assertThat(porArchivo.getChequeraPagoId()).isEqualTo(5L);
        assertThat(porArchivo.getVerificador()).isEqualTo(7);
        assertThat(porArchivo.getArchivo()).isEqualTo("rapipago.txt");
        assertThat(porCuota.getImporte()).isEqualByComparingTo("123.45");

        porCuota.setAcreditacion(OffsetDateTime.parse("2026-03-17T00:00:00Z"));
        porCuota.setArchivoBancoIdAcreditacion(10L);
        when(getChequeraPagoByIdUseCase.getChequeraPagoById(5L)).thenReturn(Optional.of(pago));

        adapter.updatePagoAcreditacion(porCuota);

        assertThat(pago.getAcreditacion()).isEqualTo(OffsetDateTime.parse("2026-03-17T00:00:00Z"));
        assertThat(pago.getArchivoBancoIdAcreditacion()).isEqualTo(10L);
        verify(updateChequeraPagoUseCase).updateChequeraPago(pago);
    }

    @Test
    void createPagoComponeElRequestCompleto() {
        PagoImportacion pago = PagoImportacion.builder()
                .facultadId(6).tipoChequeraId(2).chequeraSerieId(123L).productoId(1).alternativaId(1)
                .cuotaId(2).orden(3).mes(3).anho(2026)
                .fecha(OffsetDateTime.parse("2026-03-15T00:00:00Z"))
                .acreditacion(OffsetDateTime.parse("2026-03-17T00:00:00Z"))
                .importe(new BigDecimal("123.45")).path("").archivo("rapipago.txt").observaciones("")
                .archivoBancoId(10L).archivoBancoIdAcreditacion(10L).verificador(7).tipoPagoId(3)
                .build();

        adapter.createPago(pago);

        ArgumentCaptor<CreateChequeraPagoImportacionUseCase.Request> captor =
                ArgumentCaptor.forClass(CreateChequeraPagoImportacionUseCase.Request.class);
        verify(createChequeraPagoImportacionUseCase).createChequeraPago(captor.capture());
        CreateChequeraPagoImportacionUseCase.Request request = captor.getValue();
        assertThat(request.orden()).isEqualTo(3);
        assertThat(request.acreditacion()).isEqualTo(OffsetDateTime.parse("2026-03-17T00:00:00Z"));
        assertThat(request.archivoBancoIdAcreditacion()).isEqualTo(10L);
        assertThat(request.tipoPagoId()).isEqualTo(3);
        assertThat(request.importe()).isEqualByComparingTo("123.45");
    }

    @Test
    void delegacionesSimplesUsanLosPuertosPublicos() {
        when(getNextOrdenUseCase.getNextOrden(6, 2, 123L, 1, 1, 2)).thenReturn(4);

        assertThat(adapter.nextOrden(6, 2, 123L, 1, 1, 2)).isEqualTo(4);
        adapter.deletePagosByArchivo("rapipago.txt");
        adapter.marcarPago(6, 2, 123L, 1, 1, 2);

        verify(deletePagosByArchivoUseCase).deletePagosByArchivo("rapipago.txt");
        verify(marcarPagoCuotaUseCase).marcarPago(6, 2, 123L, 1, 1, 2);
        verify(getNextOrdenUseCase).getNextOrden(6, 2, 123L, 1, 1, 2);
    }
}
