package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import um.tesoreria.core.audit.AuditBulkService;
import um.tesoreria.core.hexagonal.chequera.baja.application.service.BajaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.BorradorChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCalculo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaMotivo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaDetalleRepository;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextRepository;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PoliticaArancelariaPersonaServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 7);
    private static final BigDecimal PERSONA_ID = new BigDecimal("41702121");
    private static final Integer DOCUMENTO_ID = 1;

    private final PersonaService personaService = mock(PersonaService.class);
    private final ChequeraSerieRepository chequeraSerieRepository = mock(ChequeraSerieRepository.class);
    private final ChequeraCuotaService chequeraCuotaService = mock(ChequeraCuotaService.class);
    private final ChequeraCuotaRepository chequeraCuotaRepository = mock(ChequeraCuotaRepository.class);
    private final ChequeraPagoRepository chequeraPagoRepository = mock(ChequeraPagoRepository.class);
    private final BajaService bajaService = mock(BajaService.class);
    private final BorradorChequeraRepository borradorRepository = mock(BorradorChequeraRepository.class);
    private final PoliticaArancelariaCalculoService calculoService = mock(PoliticaArancelariaCalculoService.class);
    private final UpdateBarrasUseCase updateBarrasUseCase = mock(UpdateBarrasUseCase.class);
    private final PoliticaArancelariaDetalleRepository detalleRepository =
            mock(PoliticaArancelariaDetalleRepository.class);
    private final AuditBulkService auditBulkService = mock(AuditBulkService.class);
    private final MercadoPagoContextRepository mercadoPagoContextRepository =
            mock(MercadoPagoContextRepository.class);

    private final PoliticaArancelariaPersonaService service = new PoliticaArancelariaPersonaService(
            personaService, chequeraSerieRepository, chequeraCuotaService, chequeraCuotaRepository,
            chequeraPagoRepository, bajaService, borradorRepository, calculoService,
            updateBarrasUseCase, detalleRepository, auditBulkService, mercadoPagoContextRepository);

    private ChequeraSerie serie() {
        return ChequeraSerie.builder()
                .chequeraId(100L)
                .facultadId(3)
                .tipoChequeraId(2)
                .chequeraSerieId(18253L)
                .lectivoId(37)
                .alternativaId(1)
                .becaPorcentaje(BigDecimal.ZERO)
                .build();
    }

    private ChequeraCuota cuota() {
        return ChequeraCuota.builder()
                .chequeraCuotaId(1L)
                .facultadId(3)
                .tipoChequeraId(2)
                .chequeraSerieId(18253L)
                .productoId(3)
                .alternativaId(1)
                .cuotaId(1)
                .arancelTipoId(46)
                .vencimiento1(OffsetDateTime.parse("2026-10-10T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-10-20T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2026-11-05T00:00:00Z"))
                .importe1(new BigDecimal("100.00"))
                .importe2(new BigDecimal("110.00"))
                .importe3(new BigDecimal("120.00"))
                .importe3Original(new BigDecimal("120.00"))
                .pagado((byte) 0)
                .baja((byte) 0)
                .compensada((byte) 0)
                .manual((byte) 0)
                .build();
    }

    private PoliticaArancelariaCalculo calculo() {
        return new PoliticaArancelariaCalculo(new BigDecimal("120.00"), new BigDecimal("150.00"),
                new BigDecimal("150.00"), OffsetDateTime.parse("2026-12-17T00:00:00Z"),
                "3.2.18253.3.1.2", "MISMO_PRODUCTO");
    }

    private void prepararSerieConCuota(ChequeraCuota cuota) {
        when(chequeraSerieRepository.findPoliticaByPersonaIdAndDocumentoId(any(), any()))
                .thenReturn(List.of(serie()));
        when(bajaService.findAllByChequeraIdIn(any())).thenReturn(List.of());
        when(borradorRepository.findSeriesConBorradorAbierto(anyInt(), any())).thenReturn(Set.of());
        when(chequeraCuotaRepository.findAllPoliticaBySeries(anyInt(), anyInt(), any(), anyInt()))
                .thenReturn(List.of(cuota));
        when(chequeraPagoRepository.findCuotaKeysBySeries(anyInt(), anyInt(), any())).thenReturn(Set.of());
        when(calculoService.calcular(any(), any(), any(), any())).thenReturn(calculo());
        when(updateBarrasUseCase.calculateCodigoBarras(any())).thenReturn("2550320001");
    }

    @Test
    void aplicaYGuardaLaCuotaConDatosReales() {
        ChequeraCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(chequeraCuotaRepository.findByChequeraCuotaIdForUpdate(1L)).thenReturn(Optional.of(cuota));

        var resultado = service.procesar(PERSONA_ID, DOCUMENTO_ID,
                PoliticaArancelariaContexto.manual(HOY, 37, false));

        assertThat(resultado.getCuotasActualizadas()).isEqualTo(1);
        assertThat(resultado.getCuotasOmitidas()).isZero();
        assertThat(cuota.getImporte3()).isEqualByComparingTo("150.00");
        assertThat(cuota.getVencimiento3()).isEqualTo(OffsetDateTime.parse("2026-12-17T00:00:00Z"));
        assertThat(cuota.getManual()).isEqualTo((byte) 1);
        assertThat(cuota.getCodigoBarras()).isEqualTo("2550320001");
        verify(chequeraCuotaService).saveAll(any());
    }

    @Test
    void dryRunCalculaPeroNoGuarda() {
        ChequeraCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(chequeraCuotaService.findByChequeraCuotaId(1L)).thenReturn(cuota);

        var resultado = service.procesar(PERSONA_ID, DOCUMENTO_ID,
                PoliticaArancelariaContexto.manual(HOY, 37, true));

        assertThat(resultado.isDryRun()).isTrue();
        assertThat(resultado.getCuotasActualizadas()).isEqualTo(1);
        assertThat(resultado.getDetalles().get(0).getImporte3Despues()).isEqualByComparingTo("150.00");
        assertThat(cuota.getImporte3()).isEqualByComparingTo("120.00");
        verify(chequeraCuotaService, never()).saveAll(any());
    }

    @Test
    void omiteCuotaConPagoRegistrado() {
        ChequeraCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(chequeraCuotaRepository.findByChequeraCuotaIdForUpdate(1L)).thenReturn(Optional.of(cuota));
        when(chequeraPagoRepository.findCuotaKeysBySeries(anyInt(), anyInt(), any()))
                .thenReturn(Set.of(cuota.cuotaKey()));

        var resultado = service.procesar(PERSONA_ID, DOCUMENTO_ID,
                PoliticaArancelariaContexto.manual(HOY, 37, false));

        assertThat(resultado.getCuotasOmitidas()).isEqualTo(1);
        assertThat(resultado.getDetalles().get(0).getMotivo())
                .isEqualTo(PoliticaArancelariaMotivo.CON_PAGO_REGISTRADO);
        verify(chequeraCuotaService, never()).saveAll(any());
    }

    @Test
    void omiteSerieConBorradorAbierto() {
        when(chequeraSerieRepository.findPoliticaByPersonaIdAndDocumentoId(any(), any()))
                .thenReturn(List.of(serie()));
        when(bajaService.findAllByChequeraIdIn(any())).thenReturn(List.of());
        when(borradorRepository.findSeriesConBorradorAbierto(anyInt(), any()))
                .thenReturn(Set.of(18253L));

        var resultado = service.procesar(PERSONA_ID, DOCUMENTO_ID,
                PoliticaArancelariaContexto.manual(HOY, 37, false));

        assertThat(resultado.getSeriesOmitidas()).isEqualTo(1);
        assertThat(resultado.getCuotasEvaluadas()).isZero();
        assertThat(resultado.getDetalles().get(0).getMotivo())
                .isEqualTo(PoliticaArancelariaMotivo.BORRADOR_ABIERTO);
        verify(chequeraCuotaService, never()).saveAll(any());
    }

    @Test
    void omiteCuotaQueSePagoEntreLaSeleccionYElLock() {
        ChequeraCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        ChequeraCuota pagada = cuota();
        pagada.setPagado((byte) 1);
        when(chequeraCuotaRepository.findByChequeraCuotaIdForUpdate(1L)).thenReturn(Optional.of(pagada));

        var resultado = service.procesar(PERSONA_ID, DOCUMENTO_ID,
                PoliticaArancelariaContexto.manual(HOY, 37, false));

        assertThat(resultado.getCuotasOmitidas()).isEqualTo(1);
        assertThat(resultado.getDetalles().get(0).getEstado())
                .isEqualTo(PoliticaArancelariaTareaEstado.OMITIDA);
        assertThat(resultado.getDetalles().get(0).getMotivo())
                .isEqualTo(PoliticaArancelariaMotivo.PAGADA_ENTRE_SELECCION_Y_UPDATE);
        verify(chequeraCuotaService, never()).saveAll(any());
    }

    @Test
    void marcaChangedEnLosContextosActivosDeLasCuotasActualizadas() {
        ChequeraCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(chequeraCuotaRepository.findByChequeraCuotaIdForUpdate(1L)).thenReturn(Optional.of(cuota));
        var contexto = MercadoPagoContext.builder()
                .mercadoPagoContextId(77L)
                .chequeraCuotaId(1L)
                .changed((byte) 0)
                .activo((byte) 1)
                .build();
        when(mercadoPagoContextRepository.findAllByChequeraCuotaIdInAndActivo(any(), eq((byte) 1)))
                .thenReturn(List.of(contexto));

        service.procesar(PERSONA_ID, DOCUMENTO_ID, PoliticaArancelariaContexto.manual(HOY, 37, false));

        assertThat(contexto.getChanged()).isEqualTo((byte) 1);
        verify(mercadoPagoContextRepository).saveAll(any());
    }

    @Test
    void dryRunNoMarcaContextos() {
        ChequeraCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(chequeraCuotaService.findByChequeraCuotaId(1L)).thenReturn(cuota);

        service.procesar(PERSONA_ID, DOCUMENTO_ID, PoliticaArancelariaContexto.manual(HOY, 37, true));

        verifyNoInteractions(mercadoPagoContextRepository);
    }

    @Test
    @SuppressWarnings("unchecked")
    void creaContextoPendienteParaCuotaCorregidaSinContexto() {
        ChequeraCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(chequeraCuotaRepository.findByChequeraCuotaIdForUpdate(1L)).thenReturn(Optional.of(cuota));
        when(mercadoPagoContextRepository.findAllByChequeraCuotaIdInAndActivo(any(), eq((byte) 1)))
                .thenReturn(List.of());

        service.procesar(PERSONA_ID, DOCUMENTO_ID, PoliticaArancelariaContexto.manual(HOY, 37, false));

        var captor = ArgumentCaptor.forClass(List.class);
        verify(mercadoPagoContextRepository).saveAll(captor.capture());
        List<MercadoPagoContext> guardados = captor.getValue();
        assertThat(guardados).singleElement().satisfies(contexto -> {
            assertThat(contexto.getChequeraCuotaId()).isEqualTo(1L);
            assertThat(contexto.getFechaVencimiento())
                    .isEqualTo(OffsetDateTime.parse("2026-12-17T00:00:00Z"));
            assertThat(contexto.getImporte()).isEqualByComparingTo("150.00");
            assertThat(contexto.getChanged()).isEqualTo((byte) 1);
            assertThat(contexto.getActivo()).isEqualTo((byte) 1);
        });
    }
}
