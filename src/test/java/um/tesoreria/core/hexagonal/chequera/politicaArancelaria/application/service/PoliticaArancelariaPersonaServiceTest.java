package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import um.tesoreria.core.audit.AuditBulkService;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCalculo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContextoMercadoPago;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaMotivo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSerie;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCuotaGateway;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaDetalleRepository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaProcesoGateway;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaSerieGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PoliticaArancelariaPersonaServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 7);
    private static final BigDecimal PERSONA_ID = new BigDecimal("41702121");
    private static final Integer DOCUMENTO_ID = 1;

    private final PoliticaArancelariaProcesoGateway procesoGateway = mock(PoliticaArancelariaProcesoGateway.class);
    private final PoliticaArancelariaSerieGateway serieGateway = mock(PoliticaArancelariaSerieGateway.class);
    private final PoliticaArancelariaCuotaGateway cuotaGateway = mock(PoliticaArancelariaCuotaGateway.class);
    private final PoliticaArancelariaCalculoService calculoService = mock(PoliticaArancelariaCalculoService.class);
    private final PoliticaArancelariaDetalleRepository detalleRepository =
            mock(PoliticaArancelariaDetalleRepository.class);
    private final AuditBulkService auditBulkService = mock(AuditBulkService.class);

    private final PoliticaArancelariaPersonaService service = new PoliticaArancelariaPersonaService(
            procesoGateway, serieGateway, cuotaGateway, calculoService, detalleRepository, auditBulkService);

    private PoliticaArancelariaSerie serie() {
        return PoliticaArancelariaSerie.builder()
                .chequeraId(100L)
                .facultadId(3)
                .tipoChequeraId(2)
                .chequeraSerieId(18253L)
                .lectivoId(37)
                .alternativaId(1)
                .becaPorcentaje(BigDecimal.ZERO)
                .build();
    }

    private PoliticaArancelariaCuota cuota() {
        return PoliticaArancelariaCuota.builder()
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

    private void prepararSerieConCuota(PoliticaArancelariaCuota cuota) {
        when(serieGateway.findPoliticaByPersonaIdAndDocumentoId(any(), any()))
                .thenReturn(List.of(serie()));
        when(procesoGateway.findChequeraIdsConBaja(any())).thenReturn(Set.of());
        when(procesoGateway.findSeriesConBorradorAbierto(anyInt(), any())).thenReturn(Set.of());
        when(cuotaGateway.findAllPoliticaBySeries(anyInt(), anyInt(), any(), anyInt()))
                .thenReturn(List.of(cuota));
        when(procesoGateway.findCuotaKeysBySeries(anyInt(), anyInt(), any())).thenReturn(Set.of());
        when(calculoService.calcular(any(), any(), any())).thenReturn(calculo());
        when(cuotaGateway.calcularCodigoBarras(any())).thenReturn("2550320001");
    }

    @Test
    void aplicaYGuardaLaCuotaConDatosReales() {
        PoliticaArancelariaCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(cuotaGateway.findByIdForUpdate(1L)).thenReturn(Optional.of(cuota));

        var resultado = service.procesar(PERSONA_ID, DOCUMENTO_ID,
                PoliticaArancelariaContexto.manual(HOY, 37, false));

        assertThat(resultado.getCuotasActualizadas()).isEqualTo(1);
        assertThat(resultado.getCuotasOmitidas()).isZero();
        assertThat(cuota.getImporte3()).isEqualByComparingTo("150.00");
        assertThat(cuota.getVencimiento3()).isEqualTo(OffsetDateTime.parse("2026-12-17T00:00:00Z"));
        assertThat(cuota.getManual()).isEqualTo((byte) 1);
        assertThat(cuota.getCodigoBarras()).isEqualTo("2550320001");
        verify(cuotaGateway).saveAll(any());
    }

    @Test
    void dryRunCalculaPeroNoGuarda() {
        PoliticaArancelariaCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(cuotaGateway.findById(1L)).thenReturn(Optional.of(cuota));

        var resultado = service.procesar(PERSONA_ID, DOCUMENTO_ID,
                PoliticaArancelariaContexto.manual(HOY, 37, true));

        assertThat(resultado.isDryRun()).isTrue();
        assertThat(resultado.getCuotasActualizadas()).isEqualTo(1);
        assertThat(resultado.getDetalles().get(0).getImporte3Despues()).isEqualByComparingTo("150.00");
        assertThat(cuota.getImporte3()).isEqualByComparingTo("120.00");
        verify(cuotaGateway, never()).saveAll(any());
    }

    @Test
    void omiteCuotaConPagoRegistrado() {
        PoliticaArancelariaCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(cuotaGateway.findByIdForUpdate(1L)).thenReturn(Optional.of(cuota));
        when(procesoGateway.findCuotaKeysBySeries(anyInt(), anyInt(), any()))
                .thenReturn(Set.of(cuota.cuotaKey()));

        var resultado = service.procesar(PERSONA_ID, DOCUMENTO_ID,
                PoliticaArancelariaContexto.manual(HOY, 37, false));

        assertThat(resultado.getCuotasOmitidas()).isEqualTo(1);
        assertThat(resultado.getDetalles().get(0).getMotivo())
                .isEqualTo(PoliticaArancelariaMotivo.CON_PAGO_REGISTRADO);
        verify(cuotaGateway, never()).saveAll(any());
    }

    @Test
    void omiteSerieConBorradorAbierto() {
        when(serieGateway.findPoliticaByPersonaIdAndDocumentoId(any(), any()))
                .thenReturn(List.of(serie()));
        when(procesoGateway.findChequeraIdsConBaja(any())).thenReturn(Set.of());
        when(procesoGateway.findSeriesConBorradorAbierto(anyInt(), any()))
                .thenReturn(Set.of(18253L));

        var resultado = service.procesar(PERSONA_ID, DOCUMENTO_ID,
                PoliticaArancelariaContexto.manual(HOY, 37, false));

        assertThat(resultado.getSeriesOmitidas()).isEqualTo(1);
        assertThat(resultado.getCuotasEvaluadas()).isZero();
        assertThat(resultado.getDetalles().get(0).getMotivo())
                .isEqualTo(PoliticaArancelariaMotivo.BORRADOR_ABIERTO);
        verify(cuotaGateway, never()).saveAll(any());
    }

    @Test
    void omiteCuotaQueSePagoEntreLaSeleccionYElLock() {
        PoliticaArancelariaCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        PoliticaArancelariaCuota pagada = cuota();
        pagada.setPagado((byte) 1);
        when(cuotaGateway.findByIdForUpdate(1L)).thenReturn(Optional.of(pagada));

        var resultado = service.procesar(PERSONA_ID, DOCUMENTO_ID,
                PoliticaArancelariaContexto.manual(HOY, 37, false));

        assertThat(resultado.getCuotasOmitidas()).isEqualTo(1);
        assertThat(resultado.getDetalles().get(0).getEstado())
                .isEqualTo(PoliticaArancelariaTareaEstado.OMITIDA);
        assertThat(resultado.getDetalles().get(0).getMotivo())
                .isEqualTo(PoliticaArancelariaMotivo.PAGADA_ENTRE_SELECCION_Y_UPDATE);
        verify(cuotaGateway, never()).saveAll(any());
    }

    @Test
    void marcaChangedEnLosContextosActivosDeLasCuotasActualizadas() {
        PoliticaArancelariaCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(cuotaGateway.findByIdForUpdate(1L)).thenReturn(Optional.of(cuota));
        when(procesoGateway.marcarContextosPendientes(any())).thenReturn(Set.of(1L));

        service.procesar(PERSONA_ID, DOCUMENTO_ID, PoliticaArancelariaContexto.manual(HOY, 37, false));

        verify(procesoGateway).marcarContextosPendientes(List.of(1L));
        verify(procesoGateway, never()).guardarContextosPendientes(any());
    }

    @Test
    void dryRunNoMarcaContextos() {
        PoliticaArancelariaCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(cuotaGateway.findById(1L)).thenReturn(Optional.of(cuota));

        service.procesar(PERSONA_ID, DOCUMENTO_ID, PoliticaArancelariaContexto.manual(HOY, 37, true));

        verify(procesoGateway, never()).marcarContextosPendientes(any());
        verify(procesoGateway, never()).guardarContextosPendientes(any());
    }

    @Test
    void conservaImporte3SinReferenciaYRenuevaFechaYMarcaContextos() {
        PoliticaArancelariaCuota cuota = cuota();
        cuota.setImporte2(new BigDecimal("44000.00"));
        cuota.setImporte3(new BigDecimal("52000.00"));
        cuota.setImporte3Original(new BigDecimal("46000.00"));
        prepararSerieConCuota(cuota);
        when(cuotaGateway.findByIdForUpdate(1L)).thenReturn(Optional.of(cuota));
        when(calculoService.calcular(any(), any(), any())).thenReturn(
                new PoliticaArancelariaCalculo(new BigDecimal("46000.00"), BigDecimal.ZERO,
                        new BigDecimal("52000.00"), OffsetDateTime.parse("2026-12-17T00:00:00Z"),
                        null, "IMPORTE_CONSERVADO"));
        when(procesoGateway.marcarContextosPendientes(any())).thenReturn(Set.of(1L));

        var resultado = service.procesar(PERSONA_ID, DOCUMENTO_ID,
                PoliticaArancelariaContexto.manual(HOY, 37, false));

        assertThat(resultado.getCuotasActualizadas()).isEqualTo(1);
        assertThat(cuota.getImporte3()).isEqualByComparingTo("52000.00");
        assertThat(cuota.getVencimiento3()).isEqualTo(OffsetDateTime.parse("2026-12-17T00:00:00Z"));
        assertThat(resultado.getDetalles().get(0).getRegla()).isEqualTo("IMPORTE_CONSERVADO");
        verify(cuotaGateway).saveAll(any());
        verify(procesoGateway).marcarContextosPendientes(List.of(1L));
    }

    @Test
    @SuppressWarnings("unchecked")
    void creaContextoPendienteParaCuotaCorregidaSinContexto() {
        PoliticaArancelariaCuota cuota = cuota();
        prepararSerieConCuota(cuota);
        when(cuotaGateway.findByIdForUpdate(1L)).thenReturn(Optional.of(cuota));
        when(procesoGateway.marcarContextosPendientes(any())).thenReturn(Set.of());

        service.procesar(PERSONA_ID, DOCUMENTO_ID, PoliticaArancelariaContexto.manual(HOY, 37, false));

        var captor = ArgumentCaptor.forClass(List.class);
        verify(procesoGateway).guardarContextosPendientes(captor.capture());
        List<PoliticaArancelariaContextoMercadoPago> guardados = captor.getValue();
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
