package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.FacturacionElectronicaAutomaticaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.FacturadorAfipException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ComprobanteFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoIntentoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.FacturaElectronicaRegistro;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.IntentoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PagoFacturable;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.RespuestaConsultaFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.RespuestaFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ResultadoProcesamiento;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.TrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.FacturadorAfipPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.PagoFacturableRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.SerializadorFacturacionPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.TrabajoFacturacionRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EmisionFacturacionServiceTest {

    @Mock TrabajoFacturacionRepository trabajos;
    @Mock PagoFacturableRepository pagos;
    @Mock FacturadorAfipPort facturador;
    @Mock SerializadorFacturacionPort serializador;

    private FacturacionElectronicaAutomaticaProperties properties;
    private EmisionFacturacionService service;

    @BeforeEach
    void setUp() {
        properties = new FacturacionElectronicaAutomaticaProperties();
        properties.setStaleMinutes(5);
        properties.setMaxIntentos(8);
        properties.setLoteManual(20);
        properties.setCircuitBreakerFallos(5);
        properties.setCircuitBreakerPausaMinutos(10);
        properties.setComprobanteId(14);
        Clock clock = Clock.fixed(Instant.parse("2026-12-15T12:00:00Z"), ZoneId.of("America/Argentina/Buenos_Aires"));
        service = new EmisionFacturacionService(trabajos, pagos, facturador, new PreparadorFacturacion(),
                properties, serializador, clock);
        when(trabajos.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(trabajos.saveIntento(any())).thenAnswer(inv -> inv.getArgument(0));
        when(trabajos.countIntentosByTrabajoId(anyLong())).thenReturn(0L);
    }

    @Test
    void emiteYRegistraLaFactura() {
        TrabajoFacturacion trabajo = trabajo(EstadoTrabajoFacturacion.EN_PROCESO, 1);
        when(trabajos.reclamarSiguiente(any(), any()))
                .thenReturn(Optional.of(trabajo), Optional.empty());
        when(pagos.findFacturaId(10L)).thenReturn(Optional.empty());
        when(pagos.findPago(10L)).thenReturn(Optional.of(pago()));
        when(pagos.findComprobante(14)).thenReturn(Optional.of(comprobante()));
        when(pagos.findDatosFiscales(331566L)).thenReturn(Optional.empty());
        when(pagos.findUltimoNumeroComprobante(14)).thenReturn(Optional.of(76L));
        when(facturador.emitir(any())).thenReturn(RespuestaFacturacion.builder()
                .resultado("A").cae("86452124210233").vencimientoCae("20261231").numeroComprobante(77L).build());
        when(pagos.guardarFactura(any())).thenAnswer(inv -> {
            FacturaElectronicaRegistro registro = inv.getArgument(0);
            registro.setFacturacionElectronicaId(500L);
            return registro;
        });

        ResultadoProcesamiento resultado = service.procesarLote(10);

        assertThat(resultado.getEmitidas()).isEqualTo(1);
        assertThat(resultado.getProcesados()).isEqualTo(1);

        ArgumentCaptor<FacturaElectronicaRegistro> facturaCaptor = ArgumentCaptor.forClass(FacturaElectronicaRegistro.class);
        verify(pagos).guardarFactura(facturaCaptor.capture());
        FacturaElectronicaRegistro factura = facturaCaptor.getValue();
        assertThat(factura.getChequeraPagoId()).isEqualTo(10L);
        assertThat(factura.getNumeroComprobante()).isEqualTo(77L);
        assertThat(factura.getCae()).isEqualTo("86452124210233");
        assertThat(factura.getTipoDocumento()).isEqualTo("DU");
        assertThat(factura.getApellido()).isEqualTo("CIVELLI CAMARGO");
        assertThat(factura.getCondicionIva()).isEqualTo("Consumidor Final");
        assertThat(factura.getFechaRecibo()).isEqualTo(OffsetDateTime.parse("2026-12-15T00:00:00Z"));

        ArgumentCaptor<IntentoFacturacion> intentoCaptor = ArgumentCaptor.forClass(IntentoFacturacion.class);
        verify(trabajos, times(2)).saveIntento(intentoCaptor.capture());
        assertThat(intentoCaptor.getAllValues()).allSatisfy(i -> {
            assertThat(i.getNumeroEsperado()).isEqualTo(77L);
            assertThat(i.getEstado()).isEqualTo(EstadoIntentoFacturacion.RESPUESTA_RECIBIDA);
        });

        ArgumentCaptor<TrabajoFacturacion> trabajoCaptor = ArgumentCaptor.forClass(TrabajoFacturacion.class);
        verify(trabajos, times(1)).save(trabajoCaptor.capture());
        assertThat(trabajoCaptor.getValue().getEstado()).isEqualTo(EstadoTrabajoFacturacion.EMITIDA);
        assertThat(trabajoCaptor.getValue().getFacturacionElectronicaId()).isEqualTo(500L);
        assertThat(trabajoCaptor.getValue().getEmitido()).isEqualTo(OffsetDateTime.parse("2026-12-15T12:00:00Z"));
    }

    @Test
    void omiteSiElPagoYaTieneFactura() {
        when(trabajos.reclamarSiguiente(any(), any()))
                .thenReturn(Optional.of(trabajo(EstadoTrabajoFacturacion.EN_PROCESO, 1)), Optional.empty());
        when(pagos.findFacturaId(10L)).thenReturn(Optional.of(99L));

        ResultadoProcesamiento resultado = service.procesarLote(10);

        assertThat(resultado.getOmitidas()).isEqualTo(1);
        assertThat(resultado.getEmitidas()).isZero();
        verify(facturador, never()).emitir(any());
    }

    @Test
    void afipRechazadoQuedaRechazadaSinReintento() {
        when(trabajos.reclamarSiguiente(any(), any()))
                .thenReturn(Optional.of(trabajo(EstadoTrabajoFacturacion.EN_PROCESO, 1)), Optional.empty());
        prepararPagoBase();
        when(facturador.emitir(any())).thenReturn(RespuestaFacturacion.builder()
                .resultado("R").cae("").numeroComprobante(0L).build());

        ResultadoProcesamiento resultado = service.procesarLote(10);

        assertThat(resultado.getRechazadas()).isEqualTo(1);
        ArgumentCaptor<TrabajoFacturacion> captor = ArgumentCaptor.forClass(TrabajoFacturacion.class);
        verify(trabajos).save(captor.capture());
        assertThat(captor.getValue().getEstado()).isEqualTo(EstadoTrabajoFacturacion.RECHAZADA);
        assertThat(captor.getValue().getUltimoErrorCodigo()).isEqualTo("AFIP_RECHAZO");
        verify(pagos, never()).guardarFactura(any());
    }

    @Test
    void timeoutDeAfipQuedaEnRevisionYNoSeReintentaSolo() {
        when(trabajos.reclamarSiguiente(any(), any()))
                .thenReturn(Optional.of(trabajo(EstadoTrabajoFacturacion.EN_PROCESO, 1)), Optional.empty());
        prepararPagoBase();
        when(facturador.emitir(any())).thenThrow(new FacturadorAfipException(
                FacturadorAfipException.Tipo.INCIERTO, "TIMEOUT_AFIP", "Read timed out"));

        ResultadoProcesamiento resultado = service.procesarLote(10);

        assertThat(resultado.getRevision()).isEqualTo(1);
        ArgumentCaptor<TrabajoFacturacion> captor = ArgumentCaptor.forClass(TrabajoFacturacion.class);
        verify(trabajos).save(captor.capture());
        assertThat(captor.getValue().getEstado()).isEqualTo(EstadoTrabajoFacturacion.REQUIERE_REVISION);
        assertThat(captor.getValue().getUltimoErrorCodigo()).isEqualTo("TIMEOUT_AFIP");
        assertThat(captor.getValue().getProximoIntento()).isNull();
    }

    @Test
    void errorTransitorioProgramaBackoffYRespetaMaximoDeIntentos() {
        TrabajoFacturacion trabajo = trabajo(EstadoTrabajoFacturacion.EN_PROCESO, 1);
        when(trabajos.reclamarSiguiente(any(), any())).thenReturn(Optional.of(trabajo), Optional.empty());
        prepararPagoBase();
        when(facturador.emitir(any())).thenThrow(new FacturadorAfipException(
                FacturadorAfipException.Tipo.TRANSITORIO, "CONEXION", "Connection refused"));

        ResultadoProcesamiento resultado = service.procesarLote(10);

        assertThat(resultado.getTransitorias()).isEqualTo(1);
        ArgumentCaptor<TrabajoFacturacion> captor = ArgumentCaptor.forClass(TrabajoFacturacion.class);
        verify(trabajos).save(captor.capture());
        assertThat(captor.getValue().getEstado()).isEqualTo(EstadoTrabajoFacturacion.ERROR_TRANSITORIO);
        assertThat(captor.getValue().getProximoIntento())
                .isEqualTo(OffsetDateTime.parse("2026-12-15T12:01:00Z"));
    }

    @Test
    void transitorioConIntentosAgotadosPasaARevision() {
        TrabajoFacturacion trabajo = trabajo(EstadoTrabajoFacturacion.EN_PROCESO, 8);
        when(trabajos.reclamarSiguiente(any(), any())).thenReturn(Optional.of(trabajo), Optional.empty());
        prepararPagoBase();
        when(facturador.emitir(any())).thenThrow(new FacturadorAfipException(
                FacturadorAfipException.Tipo.TRANSITORIO, "CONEXION", "Connection refused"));

        ResultadoProcesamiento resultado = service.procesarLote(10);

        assertThat(resultado.getRevision()).isEqualTo(1);
        ArgumentCaptor<TrabajoFacturacion> captor = ArgumentCaptor.forClass(TrabajoFacturacion.class);
        verify(trabajos).save(captor.capture());
        assertThat(captor.getValue().getEstado()).isEqualTo(EstadoTrabajoFacturacion.REQUIERE_REVISION);
        assertThat(captor.getValue().getUltimoErrorCodigo()).isEqualTo("MAX_INTENTOS");
    }

    @Test
    void circuitBreakerCortaElLoteTrasLosFallosConfigurados() {
        properties.setCircuitBreakerFallos(1);
        when(trabajos.reclamarSiguiente(any(), any()))
                .thenReturn(Optional.of(trabajo(EstadoTrabajoFacturacion.EN_PROCESO, 1)), Optional.empty());
        prepararPagoBase();
        when(facturador.emitir(any())).thenThrow(new FacturadorAfipException(
                FacturadorAfipException.Tipo.TRANSITORIO, "CONEXION", "down"));

        ResultadoProcesamiento primero = service.procesarLote(10);
        ResultadoProcesamiento segundo = service.procesarLote(10);

        assertThat(primero.isCircuitOpen()).isTrue();
        assertThat(primero.getProcesados()).isEqualTo(1);
        assertThat(segundo.isCircuitOpen()).isTrue();
        verify(trabajos, times(1)).reclamarSiguiente(any(), any());
    }

    @Test
    void recuperaLeaseVencidoInciertoARevisionYElRestoAPendiente() {
        TrabajoFacturacion incierto = trabajo(EstadoTrabajoFacturacion.EN_PROCESO, 1);
        incierto.setTrabajoId(1L);
        TrabajoFacturacion sinIntento = trabajo(EstadoTrabajoFacturacion.EN_PROCESO, 1);
        sinIntento.setTrabajoId(2L);
        when(trabajos.findEnProcesoConLeaseVencido(any())).thenReturn(List.of(incierto, sinIntento));
        when(trabajos.findUltimoIntento(1L)).thenReturn(Optional.of(IntentoFacturacion.builder()
                .estado(EstadoIntentoFacturacion.ENVIADO).build()));
        when(trabajos.findUltimoIntento(2L)).thenReturn(Optional.empty());

        int recuperados = service.recuperarVencidos();

        assertThat(recuperados).isEqualTo(2);
        verify(trabajos).save(incierto);
        verify(trabajos).save(sinIntento);
        assertThat(incierto.getEstado()).isEqualTo(EstadoTrabajoFacturacion.REQUIERE_REVISION);
        assertThat(incierto.getUltimoErrorCodigo()).isEqualTo("LEASE_VENCIDO");
        assertThat(sinIntento.getEstado()).isEqualTo(EstadoTrabajoFacturacion.PENDIENTE);
    }

    @Test
    void reconciliaComprobanteEncontradoYCoincidente() {
        TrabajoFacturacion trabajo = trabajo(EstadoTrabajoFacturacion.REQUIERE_REVISION, 1);
        IntentoFacturacion intento = IntentoFacturacion.builder()
                .intentoId(7L).trabajoId(1L).chequeraPagoId(10L).numeroIntento(1)
                .estado(EstadoIntentoFacturacion.INDETERMINADO).numeroEsperado(77L)
                .importe(new BigDecimal("216770.00")).documento("49787865")
                .fechaSolicitud(OffsetDateTime.parse("2026-12-15T12:00:00Z")).build();
        when(trabajos.findByTrabajoId(1L)).thenReturn(Optional.of(trabajo));
        when(trabajos.findUltimoIntento(1L)).thenReturn(Optional.of(intento));
        when(pagos.findComprobante(14)).thenReturn(Optional.of(comprobante()));
        when(facturador.consultar(15, 5, 77L)).thenReturn(RespuestaConsultaFacturacion.builder()
                .encontrado(true).mensaje("Comprobante encontrado.").numeroComprobante(77L)
                .cae("86452124210233").vencimientoCae("20261231").resultado("A")
                .importe(new BigDecimal("216770.00")).documento("49787865").build());
        when(pagos.findFacturaId(10L)).thenReturn(Optional.empty());
        when(pagos.findPago(10L)).thenReturn(Optional.of(pago()));
        when(pagos.findDatosFiscales(331566L)).thenReturn(Optional.empty());
        when(pagos.guardarFactura(any())).thenAnswer(inv -> {
            FacturaElectronicaRegistro registro = inv.getArgument(0);
            registro.setFacturacionElectronicaId(501L);
            return registro;
        });

        TrabajoFacturacion resultado = service.reconciliar(1L, 9L);

        assertThat(resultado.getEstado()).isEqualTo(EstadoTrabajoFacturacion.EMITIDA);
        assertThat(resultado.getFacturacionElectronicaId()).isEqualTo(501L);
        ArgumentCaptor<FacturaElectronicaRegistro> captor = ArgumentCaptor.forClass(FacturaElectronicaRegistro.class);
        verify(pagos).guardarFactura(captor.capture());
        assertThat(captor.getValue().getNumeroComprobante()).isEqualTo(77L);
        assertThat(captor.getValue().getCae()).isEqualTo("86452124210233");
        assertThat(captor.getValue().getFechaRecibo()).isEqualTo(OffsetDateTime.parse("2026-12-15T00:00:00Z"));
        verify(facturador, never()).emitir(any());
    }

    @Test
    void reconciliarNoEncontradoMantieneRevisionConMensaje() {
        TrabajoFacturacion trabajo = trabajo(EstadoTrabajoFacturacion.REQUIERE_REVISION, 1);
        IntentoFacturacion intento = IntentoFacturacion.builder()
                .numeroEsperado(77L).documento("49787865").importe(BigDecimal.TEN).build();
        when(trabajos.findByTrabajoId(1L)).thenReturn(Optional.of(trabajo));
        when(trabajos.findUltimoIntento(1L)).thenReturn(Optional.of(intento));
        when(pagos.findComprobante(14)).thenReturn(Optional.of(comprobante()));
        when(facturador.consultar(15, 5, 77L)).thenReturn(RespuestaConsultaFacturacion.builder()
                .encontrado(false).mensaje("602: No existen datos").build());

        TrabajoFacturacion resultado = service.reconciliar(1L, 9L);

        assertThat(resultado.getEstado()).isEqualTo(EstadoTrabajoFacturacion.REQUIERE_REVISION);
        assertThat(resultado.getUltimoErrorCodigo()).isEqualTo("RECONCILIACION_NO_ENCONTRADO");
        verify(pagos, never()).guardarFactura(any());
        verify(facturador, never()).emitir(any());
    }

    @Test
    void reconciliarNoCoincideMantieneRevision() {
        TrabajoFacturacion trabajo = trabajo(EstadoTrabajoFacturacion.REQUIERE_REVISION, 1);
        IntentoFacturacion intento = IntentoFacturacion.builder()
                .numeroEsperado(77L).documento("49787865").importe(new BigDecimal("216770")).build();
        when(trabajos.findByTrabajoId(1L)).thenReturn(Optional.of(trabajo));
        when(trabajos.findUltimoIntento(1L)).thenReturn(Optional.of(intento));
        when(pagos.findComprobante(14)).thenReturn(Optional.of(comprobante()));
        when(facturador.consultar(15, 5, 77L)).thenReturn(RespuestaConsultaFacturacion.builder()
                .encontrado(true).numeroComprobante(77L).cae("1").resultado("A")
                .importe(new BigDecimal("216770")).documento("11111111").build());

        TrabajoFacturacion resultado = service.reconciliar(1L, 9L);

        assertThat(resultado.getEstado()).isEqualTo(EstadoTrabajoFacturacion.REQUIERE_REVISION);
        assertThat(resultado.getUltimoErrorCodigo()).isEqualTo("RECONCILIACION_NO_COINCIDE");
        verify(pagos, never()).guardarFactura(any());
    }

    @Test
    void reintentarNoPermiteTrabajoEmitido() {
        when(trabajos.findByTrabajoId(1L)).thenReturn(Optional.of(trabajo(EstadoTrabajoFacturacion.EMITIDA, 1)));
        assertThatThrownBy(() -> service.reintentar(1L, 9L))
                .isInstanceOf(FacturacionElectronicaAutomaticaException.class);
    }

    @Test
    void reintentarReiniciaContadoresYEstado() {
        TrabajoFacturacion trabajo = trabajo(EstadoTrabajoFacturacion.ERROR_TRANSITORIO, 8);
        trabajo.setUltimoErrorCodigo("CONEXION");
        when(trabajos.findByTrabajoId(1L)).thenReturn(Optional.of(trabajo));

        TrabajoFacturacion resultado = service.reintentar(1L, 9L);

        assertThat(resultado.getEstado()).isEqualTo(EstadoTrabajoFacturacion.PENDIENTE);
        assertThat(resultado.getIntentos()).isZero();
        assertThat(resultado.getProximoIntento()).isEqualTo(OffsetDateTime.parse("2026-12-15T12:00:00Z"));
        assertThat(resultado.getUltimoErrorCodigo()).isNull();
    }

    private void prepararPagoBase() {
        when(pagos.findFacturaId(10L)).thenReturn(Optional.empty());
        when(pagos.findPago(10L)).thenReturn(Optional.of(pago()));
        when(pagos.findComprobante(14)).thenReturn(Optional.of(comprobante()));
        when(pagos.findDatosFiscales(331566L)).thenReturn(Optional.empty());
        when(pagos.findUltimoNumeroComprobante(14)).thenReturn(Optional.of(76L));
    }

    private TrabajoFacturacion trabajo(EstadoTrabajoFacturacion estado, int intentos) {
        return TrabajoFacturacion.builder()
                .trabajoId(1L).chequeraPagoId(10L).estado(estado).intentos(intentos)
                .build();
    }

    private PagoFacturable pago() {
        return PagoFacturable.builder()
                .chequeraPagoId(10L).chequeraId(331566L)
                .facultadId(15).tipoChequeraId(400).chequeraSerieId(1592L)
                .productoId(3).alternativaId(1).cuotaId(10)
                .personaId(new BigDecimal("49787865"))
                .personaApellido("CIVELLI CAMARGO").personaNombre("Lorenzo Dante")
                .importe(new BigDecimal("216770.00"))
                .build();
    }

    private ComprobanteFacturacion comprobante() {
        return ComprobanteFacturacion.builder()
                .comprobanteId(14).descripcion("Recibos C").facturacionElectronica((byte) 1)
                .comprobanteAfipId(15).puntoVenta(5).build();
    }
}
