package um.tesoreria.core.hexagonal.mercadoPagoContext.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.client.tesoreria.mercadopago.PreferenceClient;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception.ChequeraCuotaException;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.ConsistenciaCuotaContextoPolicy;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.CuotaLockRegistry;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.VencimientoMercadoPagoResolver;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.EstadoConsistencia;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.PreferenciaPatch;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.VencimientoMercadoPago;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextRepository;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto.MercadoPagoContextDto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.UMPreferenceMPDto;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificarConsistenciaCuotaUseCaseImplTest {

    private static final Long CUOTA_ID = 10L;
    private static final Long CONTEXTO_ID = 77L;
    private static final OffsetDateTime VENCIMIENTO_1 = OffsetDateTime.parse("2026-12-01T00:00:00Z");
    private static final OffsetDateTime VENCIMIENTO_2 = OffsetDateTime.parse("2026-12-05T00:00:00Z");
    private static final OffsetDateTime VENCIMIENTO_3 = OffsetDateTime.parse("2026-12-20T00:00:00Z");
    private static final BigDecimal IMPORTE_3 = new BigDecimal("130.0000");

    @Mock
    private ChequeraCuotaService chequeraCuotaService;

    @Mock
    private MercadoPagoContextRepository contextoRepository;

    @Mock
    private VencimientoMercadoPagoResolver vencimientoResolver;

    @Mock
    private PreferenceClient preferenceClient;

    private VerificarConsistenciaCuotaUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        var clock = Clock.fixed(Instant.parse("2026-12-08T12:00:00Z"),
                ZoneId.of("America/Argentina/Buenos_Aires"));
        useCase = new VerificarConsistenciaCuotaUseCaseImpl(
                chequeraCuotaService,
                contextoRepository,
                vencimientoResolver,
                new ConsistenciaCuotaContextoPolicy(),
                preferenceClient,
                new CuotaLockRegistry(),
                clock);
    }

    @Test
    void cuotaInexistenteDevuelveCuotaNoEncontrada() {
        when(chequeraCuotaService.findByChequeraCuotaId(99L)).thenThrow(new ChequeraCuotaException(99L));

        var resultado = useCase.verificar(99L, false);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.CUOTA_NO_ENCONTRADA);
        verifyNoInteractions(contextoRepository, preferenceClient);
    }

    @Test
    void cuotaPagadaNoSeToca() {
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota((byte) 1));

        var resultado = useCase.verificar(CUOTA_ID, false);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.CUOTA_NO_APLICA);
        verifyNoInteractions(contextoRepository, preferenceClient);
    }

    @Test
    void sinContextoActivoNoHaceNada() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1)).thenReturn(List.of());
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());

        var resultado = useCase.verificar(CUOTA_ID, false);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.SIN_CONTEXTO);
        verifyNoInteractions(preferenceClient);
    }

    @Test
    void contextoConsistenteNoActualizaNada() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of(contexto(VENCIMIENTO_3, new BigDecimal("130"), "pref-1", "http://init/1", (byte) 0)));
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());

        var resultado = useCase.verificar(CUOTA_ID, false);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.CONSISTENTE);
        assertThat(resultado.isConsistente()).isTrue();
        assertThat(resultado.isActualizado()).isFalse();
        verifyNoInteractions(preferenceClient);
        verify(contextoRepository, never()).updatePreferencia(any(), any());
    }

    @Test
    void contextoInconsistenteActualizaLaPreferenciaConElMismoLink() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of(contexto(VENCIMIENTO_1, new BigDecimal("100"), "pref-1", "http://init/1", (byte) 0)));
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());
        when(preferenceClient.createPreference(any())).thenReturn(MercadoPagoContextDto.builder()
                .mercadoPagoContextId(CONTEXTO_ID).build());
        when(contextoRepository.findByMercadoPagoContextId(CONTEXTO_ID))
                .thenReturn(Optional.of(contexto(VENCIMIENTO_3, IMPORTE_3, "pref-1", "http://init/1", (byte) 0)));

        var resultado = useCase.verificar(CUOTA_ID, false);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.ACTUALIZADO);
        assertThat(resultado.isActualizado()).isTrue();
        assertThat(resultado.getPreferenceId()).isEqualTo("pref-1");
        assertThat(resultado.getInitPoint()).isEqualTo("http://init/1");
        assertThat(resultado.getImporteDespues()).isEqualByComparingTo(IMPORTE_3);

        var captor = ArgumentCaptor.forClass(UMPreferenceMPDto.class);
        verify(preferenceClient).createPreference(captor.capture());
        var enviado = captor.getValue().getMercadoPagoContext();
        assertThat(enviado.getFechaVencimiento()).isEqualTo(VENCIMIENTO_3);
        assertThat(enviado.getImporte()).isEqualByComparingTo(IMPORTE_3);
        assertThat(enviado.getChanged()).isEqualTo((byte) 1);
        assertThat(enviado.getPreferenceId()).isEqualTo("pref-1");
        assertThat(enviado.getInitPoint()).isEqualTo("http://init/1");
        verify(contextoRepository, never()).updatePreferencia(any(), any());
    }

    @Test
    void contextoMarcadoPendienteFuerzaLaActualizacionAunqueCoincidanLosValores() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of(contexto(VENCIMIENTO_3, IMPORTE_3, "pref-1", "http://init/1", (byte) 1)));
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());
        when(preferenceClient.createPreference(any())).thenReturn(MercadoPagoContextDto.builder()
                .mercadoPagoContextId(CONTEXTO_ID).build());
        when(contextoRepository.findByMercadoPagoContextId(CONTEXTO_ID))
                .thenReturn(Optional.of(contexto(VENCIMIENTO_3, IMPORTE_3, "pref-1", "http://init/1", (byte) 0)));

        var resultado = useCase.verificar(CUOTA_ID, false);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.ACTUALIZADO);
        verify(preferenceClient).createPreference(any());
    }

    @Test
    void sinPreferenciaActualizaSoloElContexto() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of(contexto(VENCIMIENTO_1, new BigDecimal("100"), null, null, (byte) 0)));
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());

        var resultado = useCase.verificar(CUOTA_ID, false);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.SIN_PREFERENCIA);
        assertThat(resultado.isActualizado()).isTrue();
        verifyNoInteractions(preferenceClient);

        var captor = ArgumentCaptor.forClass(PreferenciaPatch.class);
        verify(contextoRepository).updatePreferencia(captor.capture(), eq(CONTEXTO_ID));
        assertThat(captor.getValue().fechaVencimiento()).isEqualTo(VENCIMIENTO_3);
        assertThat(captor.getValue().importe()).isEqualByComparingTo(IMPORTE_3);
        // Queda pendiente (changed=1) para que el barrido diario cree la preferencia.
        assertThat(captor.getValue().changed()).isEqualTo((byte) 1);
    }

    @Test
    void conCrearSiFaltaCreaLaPreferenciaCuandoElContextoNoTieneLink() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of(contexto(VENCIMIENTO_1, new BigDecimal("100"), null, null, (byte) 0)));
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());
        when(preferenceClient.createPreference(any())).thenReturn(MercadoPagoContextDto.builder()
                .mercadoPagoContextId(CONTEXTO_ID).build());
        when(contextoRepository.findByMercadoPagoContextId(CONTEXTO_ID))
                .thenReturn(Optional.of(contexto(VENCIMIENTO_3, IMPORTE_3, "pref-nueva", "http://init/nueva", (byte) 0)));

        var resultado = useCase.verificar(CUOTA_ID, false, true);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.CREADO);
        assertThat(resultado.getPreferenceId()).isEqualTo("pref-nueva");
        assertThat(resultado.getInitPoint()).isEqualTo("http://init/nueva");
        var captor = ArgumentCaptor.forClass(UMPreferenceMPDto.class);
        verify(preferenceClient).createPreference(captor.capture());
        assertThat(captor.getValue().getMercadoPagoContext().getInitPoint()).isNull();
        assertThat(captor.getValue().getMercadoPagoContext().getChanged()).isEqualTo((byte) 1);
    }

    @Test
    void conCrearSiFaltaCreaContextoYPreferenciaCuandoLaCuotaNoTieneContexto() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of());
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());
        var nuevo = contexto(VENCIMIENTO_3, IMPORTE_3, null, null, (byte) 1);
        when(contextoRepository.save(any())).thenReturn(nuevo);
        when(preferenceClient.createPreference(any())).thenReturn(MercadoPagoContextDto.builder()
                .mercadoPagoContextId(CONTEXTO_ID).build());
        when(contextoRepository.findByMercadoPagoContextId(CONTEXTO_ID))
                .thenReturn(Optional.of(contexto(VENCIMIENTO_3, IMPORTE_3, "pref-nueva", "http://init/nueva", (byte) 0)));

        var resultado = useCase.verificar(CUOTA_ID, false, true);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.CREADO);
        verify(contextoRepository).save(any());
        verify(preferenceClient).createPreference(any());
    }

    @Test
    void sinContextoYConCrearSiFaltaEnDryRunNoEscribe() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of());
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());

        var resultado = useCase.verificar(CUOTA_ID, true, true);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.SIN_CONTEXTO);
        verify(contextoRepository, never()).save(any());
        verifyNoInteractions(preferenceClient);
    }

    @Test
    void siMercadoPagoNoDevuelveLaPreferenciaNoSeRecrea() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of(contexto(VENCIMIENTO_1, new BigDecimal("100"), "pref-1", "http://init/1", (byte) 0)));
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());
        when(preferenceClient.createPreference(any())).thenReturn(null);

        var resultado = useCase.verificar(CUOTA_ID, false);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.PREFERENCIA_NO_ENCONTRADA);
        assertThat(resultado.isActualizado()).isFalse();
        assertThat(resultado.getInitPoint()).isEqualTo("http://init/1");
        verify(contextoRepository, never()).updatePreferencia(any(), any());
    }

    @Test
    void siMercadoPagoFallaDevuelveErrorSinEscribir() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of(contexto(VENCIMIENTO_1, new BigDecimal("100"), "pref-1", "http://init/1", (byte) 0)));
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());
        when(preferenceClient.createPreference(any())).thenThrow(new IllegalStateException("MP caido"));

        var resultado = useCase.verificar(CUOTA_ID, false);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.ERROR);
        assertThat(resultado.getError()).contains("MP caido");
        verify(contextoRepository, never()).updatePreferencia(any(), any());
        verify(contextoRepository, never()).findByMercadoPagoContextId(any());
    }

    @Test
    void siLaActualizacionNoQuedaPersistidaDevuelveError() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of(contexto(VENCIMIENTO_1, new BigDecimal("100"), "pref-1", "http://init/1", (byte) 0)));
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());
        when(preferenceClient.createPreference(any())).thenReturn(MercadoPagoContextDto.builder()
                .mercadoPagoContextId(CONTEXTO_ID).build());
        when(contextoRepository.findByMercadoPagoContextId(CONTEXTO_ID))
                .thenReturn(Optional.of(contexto(VENCIMIENTO_1, new BigDecimal("100"), "pref-1", "http://init/1", (byte) 1)));

        var resultado = useCase.verificar(CUOTA_ID, false);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.ERROR);
        assertThat(resultado.getError()).contains("no quedó actualizada");
    }

    @Test
    void destinoEnElPasadoNoSePublica() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of(contexto(VENCIMIENTO_1, new BigDecimal("100"), "pref-1", "http://init/1", (byte) 0)));
        when(vencimientoResolver.seleccionar(eq(cuota), any()))
                .thenReturn(new VencimientoMercadoPago(VENCIMIENTO_1, IMPORTE_3));

        var resultado = useCase.verificar(CUOTA_ID, false);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.SIN_VENCIMIENTO_VIGENTE);
        verifyNoInteractions(preferenceClient);
    }

    @Test
    void destinoConImporteCeroNoSePublica() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of(contexto(VENCIMIENTO_1, new BigDecimal("100"), "pref-1", "http://init/1", (byte) 0)));
        when(vencimientoResolver.seleccionar(eq(cuota), any()))
                .thenReturn(new VencimientoMercadoPago(VENCIMIENTO_3, BigDecimal.ZERO));

        var resultado = useCase.verificar(CUOTA_ID, false, true);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.SIN_VENCIMIENTO_VIGENTE);
        verifyNoInteractions(preferenceClient);
        verify(contextoRepository, never()).updatePreferencia(any(), any());
    }

    @Test
    void dryRunNoEscribeNiLlamaAMercadoPago() {
        var cuota = cuota((byte) 0);
        when(chequeraCuotaService.findByChequeraCuotaId(CUOTA_ID)).thenReturn(cuota);
        when(contextoRepository.findAllByChequeraCuotaIdAndActivo(CUOTA_ID, (byte) 1))
                .thenReturn(List.of(contexto(VENCIMIENTO_1, new BigDecimal("100"), "pref-1", "http://init/1", (byte) 0)));
        when(vencimientoResolver.seleccionar(eq(cuota), any())).thenReturn(destino());

        var resultado = useCase.verificar(CUOTA_ID, true);

        assertThat(resultado.getEstado()).isEqualTo(EstadoConsistencia.INCONSISTENTE);
        assertThat(resultado.isActualizado()).isFalse();
        assertThat(resultado.getFechaVencimientoDespues()).isEqualTo(VENCIMIENTO_3);
        verifyNoInteractions(preferenceClient);
        verify(contextoRepository, never()).updatePreferencia(any(), any());
        verify(contextoRepository, never()).findByMercadoPagoContextId(any());
    }

    private ChequeraCuota cuota(Byte pagado) {
        return ChequeraCuota.builder()
                .chequeraCuotaId(CUOTA_ID)
                .facultadId(1)
                .tipoChequeraId(1)
                .chequeraSerieId(1L)
                .productoId(1)
                .alternativaId(1)
                .cuotaId(1)
                .mes(12)
                .anho(2026)
                .vencimiento1(VENCIMIENTO_1)
                .importe1(new BigDecimal("100.0000"))
                .vencimiento2(VENCIMIENTO_2)
                .importe2(new BigDecimal("110.0000"))
                .vencimiento3(VENCIMIENTO_3)
                .importe3(IMPORTE_3)
                .pagado(pagado)
                .baja((byte) 0)
                .compensada((byte) 0)
                .build();
    }

    private MercadoPagoContext contexto(OffsetDateTime fecha, BigDecimal importe, String preferenceId,
                                       String initPoint, byte changed) {
        var contexto = new MercadoPagoContext();
        contexto.setMercadoPagoContextId(CONTEXTO_ID);
        contexto.setChequeraCuotaId(CUOTA_ID);
        contexto.setFechaVencimiento(fecha);
        contexto.setImporte(importe);
        contexto.setPreferenceId(preferenceId);
        contexto.setInitPoint(initPoint);
        contexto.setChanged(changed);
        contexto.setActivo((byte) 1);
        return contexto;
    }

    private VencimientoMercadoPago destino() {
        return new VencimientoMercadoPago(VENCIMIENTO_3, IMPORTE_3);
    }

}
