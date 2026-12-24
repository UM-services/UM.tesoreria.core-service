package um.tesoreria.core.hexagonal.cobranza.importacionPago.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.ArchivoBanco;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.ArchivoImportado;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.CanalImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.CuotaImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.DebitoCobranza;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.PagoImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.ResultadoImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.SerieImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.SolicitudImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.ArchivoBancoRepository;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.ArchivoImportadoRepository;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.DebitoCobranzaRepository;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.ImportacionChequeraGateway;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.ParserArchivoPago;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.PayPerTicRendicionRepository;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.ReemplazoRepository;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.parser.DebitoDirectoFileParser;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.parser.DebitoVisaFileParser;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ImportacionPagoServiceDebitoTest {

    @Mock
    private ArchivoImportadoRepository archivoImportadoRepository;
    @Mock
    private ArchivoBancoRepository archivoBancoRepository;
    @Mock
    private ReemplazoRepository reemplazoRepository;
    @Mock
    private PayPerTicRendicionRepository payPerTicRendicionRepository;
    @Mock
    private DebitoCobranzaRepository debitoCobranzaRepository;
    @Mock
    private ImportacionChequeraGateway chequeraGateway;

    private ImportacionPagoService service;
    private final List<ArchivoBanco> filasGuardadas = new ArrayList<>();

    @BeforeEach
    void setUp() {
        List<ParserArchivoPago> parsers = List.of(new DebitoDirectoFileParser(), new DebitoVisaFileParser());
        service = new ImportacionPagoService(parsers, archivoImportadoRepository, archivoBancoRepository,
                reemplazoRepository, payPerTicRendicionRepository, debitoCobranzaRepository, chequeraGateway);

        when(archivoImportadoRepository.existsByNombre(any())).thenReturn(false);
        when(archivoImportadoRepository.save(any())).thenAnswer(invocation -> {
            ArchivoImportado cabecera = invocation.getArgument(0);
            cabecera.setId(17);
            return cabecera;
        });
        AtomicLong secuencia = new AtomicLong();
        when(archivoBancoRepository.save(any())).thenAnswer(invocation -> {
            ArchivoBanco fila = invocation.getArgument(0);
            if (fila.getId() == null) {
                fila.setId(secuencia.incrementAndGet());
            }
            filasGuardadas.add(fila);
            return fila;
        });
        when(chequeraGateway.findSerieByUnique(any(), any(), any()))
                .thenReturn(Optional.of(new SerieImportacion(1, null, null, null, null)));
        when(chequeraGateway.findCuotaByUnique(any(), any(), any(), any(), any(), any()))
                .thenAnswer(invocation -> Optional.of(new CuotaImportacion(
                        99L, 6, 2, 123L, 1, 1, invocation.getArgument(5), 3, 2026,
                        OffsetDateTime.parse("2026-03-15T00:00:00Z"),
                        new BigDecimal("123.45"), null, null, null)));
        when(chequeraGateway.findPagosByCuota(any(), any(), any(), any(), any(), any()))
                .thenReturn(List.of());
        when(chequeraGateway.nextOrden(any(), any(), any(), any(), any(), any())).thenReturn(0);
    }

    @Test
    void importaDebitoDirectoAcreditadoYRechazado() {
        when(debitoCobranzaRepository.findById(123L)).thenReturn(Optional.of(debito(123L, 1)));
        when(debitoCobranzaRepository.findById(124L)).thenReturn(Optional.of(debito(124L, 2)));

        ResultadoImportacion resultado = service.importar(SolicitudImportacion.deArchivo(
                CanalImportacion.DEBITO_DIRECTO, "debito.txt",
                archivo(detalleDebito("37", "0000000000012345", "000000000000123", ""),
                        detalleDebito("36", "0000000000005000", "000000000000124", "")),
                null, false));

        assertThat(resultado.getRegistros()).isEqualTo(2);
        assertThat(resultado.getImportados()).isEqualTo(1);
        assertThat(resultado.getRechazados()).isEqualTo(1);
        assertThat(resultado.getTotal()).isEqualByComparingTo(new BigDecimal("123.45"));

        ArgumentCaptor<PagoImportacion> pago = ArgumentCaptor.forClass(PagoImportacion.class);
        verify(chequeraGateway).createPago(pago.capture());
        assertThat(pago.getValue().getImporte()).isEqualByComparingTo(new BigDecimal("123.45"));
        assertThat(pago.getValue().getTipoPagoId()).isEqualTo(5);

        verify(debitoCobranzaRepository).marcarArchivoBanco(eq(123L), any());
        verify(debitoCobranzaRepository).marcarRechazado(eq(124L), eq("RECHAZO MOTIVO DESCONOCIDO"), any());
        assertThat(filasGuardadas).hasSize(4);
        assertThat(filasGuardadas.get(0).getImporte()).isEqualByComparingTo(new BigDecimal("123.45"));
        assertThat(filasGuardadas.get(2).getImporte()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(filasGuardadas).allMatch(fila -> fila.getPasado() == 1);
    }

    @Test
    void visaBajaElImporteDeLaCuotaCuandoElBancoInformaMenos() {
        when(debitoCobranzaRepository.findByCuota(eq(6), eq(2), eq(123L), eq(1), eq(1), eq(1),
                eq(1))).thenReturn(Optional.of(debito(55L, 1)));

        ResultadoImportacion resultado = service.importar(SolicitudImportacion.deArchivo(
                CanalImportacion.DEBITO_VISA, "visa.txt",
                archivo(detalleVisa("00", "", "00", "", "000000000010000")), null, false));

        assertThat(resultado.getImportados()).isEqualTo(1);
        assertThat(resultado.getTotal()).isEqualByComparingTo(new BigDecimal("100.00"));

        verify(chequeraGateway).actualizarImporte1Cuota(99L, new BigDecimal("100.00"));
        verify(debitoCobranzaRepository).marcarArchivoBanco(eq(55L), any());
        assertThat(filasGuardadas.get(0).getImporte()).isEqualByComparingTo(new BigDecimal("123.45"));
    }

    @Test
    void visaRechazadoNoCreaPagoYMarcaElDebito() {
        when(debitoCobranzaRepository.findByCuota(eq(6), eq(2), eq(123L), eq(1), eq(1), eq(1),
                eq(1))).thenReturn(Optional.of(debito(55L, 1)));

        ResultadoImportacion resultado = service.importar(SolicitudImportacion.deArchivo(
                CanalImportacion.DEBITO_VISA, "visa.txt",
                archivo(detalleVisa("01", "TARJETA VENCIDA", "00", "", "000000000010000")), null, false));

        assertThat(resultado.getImportados()).isZero();
        assertThat(resultado.getRechazados()).isEqualTo(1);
        verify(chequeraGateway, org.mockito.Mockito.never()).createPago(any());
        verify(debitoCobranzaRepository).marcarRechazado(eq(55L), eq("TARJETA VENCIDA"), any());
    }

    private DebitoCobranza debito(Long debitoId, Integer cuotaId) {
        return DebitoCobranza.builder()
                .debitoId(debitoId)
                .facultadId(6)
                .tipoChequeraId(2)
                .chequeraSerieId(123L)
                .productoId(1)
                .alternativaId(1)
                .cuotaId(cuotaId)
                .debitoTipoId(2)
                .rechazado((byte) 0)
                .build();
    }

    private byte[] archivo(String... lineas) {
        return (String.join("\n", lineas) + "\n").getBytes(StandardCharsets.ISO_8859_1);
    }

    private String detalleDebito(String codigoT, String importe, String debitoId, String motivo) {
        char[] registro = new char[601];
        Arrays.fill(registro, ' ');
        set(registro, 1, "3");
        set(registro, 22, codigoT);
        set(registro, 99, "20260315");
        set(registro, 152, importe);
        set(registro, 168, debitoId);
        set(registro, 209, motivo);
        return new String(registro);
    }

    private String detalleVisa(String codRechazo1, String descRechazo1, String codRechazo2,
                               String descRechazo2, String importe) {
        char[] registro = new char[300];
        Arrays.fill(registro, ' ');
        set(registro, 1, "1");
        set(registro, 43, "00010101");
        set(registro, 63, importe);
        set(registro, 95, "000000600200123");
        set(registro, 131, codRechazo1);
        set(registro, 133, descRechazo1);
        set(registro, 162, codRechazo2);
        set(registro, 164, descRechazo2);
        set(registro, 225, "150326");
        return new String(registro);
    }

    private void set(char[] registro, int posicion, String valor) {
        for (int i = 0; i < valor.length(); i++) {
            registro[posicion - 1 + i] = valor.charAt(i);
        }
    }

}
