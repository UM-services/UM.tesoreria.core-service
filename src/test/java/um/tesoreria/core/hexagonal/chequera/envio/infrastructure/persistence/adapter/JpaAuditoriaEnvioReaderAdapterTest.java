package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieLectivoDatos;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieTipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.lectivo.domain.model.Lectivo;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvio;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvioFiltro;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEvento;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEventoTipo;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioEventoTipo;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioOperacion;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitudEstado;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioTareaEstado;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioEventoEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioJobEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioJobTareaEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioSolicitudEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioEventoRepository;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioJobRepository;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioJobTareaRepository;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioSolicitudRepository;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByPersonaIdUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.ports.out.ChequeraMessageCheckRepository;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.ChequeraMessageCheck;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.GetAllChequeraImpresionCabeceraByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.GetAllChequeraImpresionDetalleByCabeceraIdsUseCase;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaAuditoriaEnvioReaderAdapterTest {

    private static final Long CHEQUERA_ID = 331541L;
    private static final Long SERIE_ID = 1567L;

    @Mock
    private GetChequeraSerieByPersonaUseCase chequeraSerieService;
    @Mock
    private GetDomicilioByPersonaIdUseCase domicilioService;
    @Mock
    private JpaEnvioSolicitudRepository solicitudRepository;
    @Mock
    private JpaEnvioEventoRepository eventoRepository;
    @Mock
    private JpaEnvioJobRepository jobRepository;
    @Mock
    private JpaEnvioJobTareaRepository tareaRepository;
    @Mock
    private ChequeraMessageCheckRepository messageCheckRepository;
    @Mock
    private GetAllChequeraImpresionCabeceraByChequeraUseCase impresionCabeceraService;
    @Mock
    private GetAllChequeraImpresionDetalleByCabeceraIdsUseCase impresionDetalleService;

    @InjectMocks
    private JpaAuditoriaEnvioReaderAdapter reader;

    @Test
    void muestraCadaIntentoDeLaBitacoraYNoDuplicaNiCuentaLasExtensionesDeDebito() {
        prepararBase();
        when(eventoRepository.findAllByChequeraIdInOrderByCreatedAsc(List.of(CHEQUERA_ID)))
                .thenReturn(List.of(
                        evento(EnvioEventoTipo.SOLICITUD, EnvioSolicitudEstado.PENDIENTE, null, 0),
                        evento(EnvioEventoTipo.ENVIADO, EnvioSolicitudEstado.ENVIADO, 7L, 1)));
        when(jobRepository.findAllByJobIdIn(any())).thenReturn(List.of(
                job(7L, EnvioOperacion.MAILING), job(8L, EnvioOperacion.EXTENDER_DEBITOS),
                job(9L, EnvioOperacion.MAILING)));
        when(tareaRepository.findAllByChequeraIdIn(List.of(CHEQUERA_ID))).thenReturn(List.of(
                tarea(7L, EnvioTareaEstado.ENVIADA), // ya está en la bitácora: no se duplica
                tarea(8L, EnvioTareaEstado.DEBITO_EXTENDIDO), // no es un envío
                tarea(9L, EnvioTareaEstado.ERROR_SMTP))); // histórico sin bitácora: se muestra

        AuditoriaEnvio envio = unicoResultado();

        assertThat(envio.getEventos())
                .filteredOn(evento -> evento.getTipo() == AuditoriaEventoTipo.ENVIO)
                .extracting(AuditoriaEvento::getEstado)
                .containsExactlyInAnyOrder("PENDIENTE", "ENVIADO", "ERROR_SMTP");
    }

    @Test
    void agrupaLasConfirmacionesDeMessageCheckPorDia() {
        prepararBase();
        when(eventoRepository.findAllByChequeraIdInOrderByCreatedAsc(List.of(CHEQUERA_ID)))
                .thenReturn(List.of());
        when(solicitudRepository.findAllByChequeraIdIn(List.of(CHEQUERA_ID)))
                .thenReturn(List.of(solicitud()));
        when(messageCheckRepository.findAllByChequeraSerieIdIn(List.of(SERIE_ID))).thenReturn(List.of(
                marca(LocalDateTime.of(2026, 11, 26, 17, 21)),
                marca(LocalDateTime.of(2026, 11, 26, 18, 23)),
                marca(LocalDateTime.of(2026, 11, 30, 19, 17))));

        AuditoriaEnvio envio = unicoResultado();

        assertThat(envio.getEventos())
                .filteredOn(evento -> evento.getTipo() == AuditoriaEventoTipo.CONTROL)
                .extracting(AuditoriaEvento::getCantidad)
                .containsExactlyInAnyOrder(2, 1);
    }

    @Test
    void usaElEstadoDelLedgerComoRespaldoCuandoTodaviaNoHayBitacora() {
        prepararBase();
        when(eventoRepository.findAllByChequeraIdInOrderByCreatedAsc(List.of(CHEQUERA_ID)))
                .thenReturn(List.of());
        when(solicitudRepository.findAllByChequeraIdIn(List.of(CHEQUERA_ID)))
                .thenReturn(List.of(solicitud()));

        AuditoriaEnvio envio = unicoResultado();

        assertThat(envio.getEventos())
                .filteredOn(evento -> evento.getTipo() == AuditoriaEventoTipo.ENVIO)
                .singleElement()
                .satisfies(evento -> {
                    assertThat(evento.getEstado()).isEqualTo("ENVIADO");
                    assertThat(evento.getIntentos()).isEqualTo(1);
                });
    }

    @Test
    void exponeLosNombresDeFacultadLectivoYTipoChequera() {
        prepararBase();
        when(eventoRepository.findAllByChequeraIdInOrderByCreatedAsc(List.of(CHEQUERA_ID)))
                .thenReturn(List.of());

        AuditoriaEnvio envio = unicoResultado();

        assertThat(envio.getFacultadNombre()).isEqualTo("Facultad de Ingeniería");
        assertThat(envio.getLectivoNombre()).isEqualTo("2026");
        assertThat(envio.getTipoChequera()).isEqualTo("Matrícula");
    }

    @Test
    void exponeLosDatosDeLaBecaDeLaCopiaImpresa() {
        prepararBase();
        when(eventoRepository.findAllByChequeraIdInOrderByCreatedAsc(List.of(CHEQUERA_ID)))
                .thenReturn(List.of());
        when(impresionCabeceraService
                .getAllChequeraImpresionCabeceraByChequera(anyInt(), anyInt(), anyLong()))
                .thenReturn(List.of(new ChequeraImpresionCabecera(
                        875396L, 15, 400, SERIE_ID,
                        OffsetDateTime.parse("2026-11-01T10:00:00-03:00"),
                        new BigDecimal("1001"), 1, 37, 1, null, null, "vtorre", 433L, (byte) 0,
                        new BigDecimal("50.00"), "RES-2026-123",
                        OffsetDateTime.parse("2026-03-01T00:00:00-03:00"), null)));
        when(impresionDetalleService.getAllChequeraImpresionDetalleByCabeceraIds(List.of(875396L)))
                .thenReturn(List.of());

        AuditoriaEnvio envio = unicoResultado();

        assertThat(envio.getEventos())
                .filteredOn(evento -> evento.getTipo() == AuditoriaEventoTipo.IMPRESION)
                .singleElement()
                .satisfies(evento -> {
                    assertThat(evento.getBecaPorcentaje()).isEqualByComparingTo("50.00");
                    assertThat(evento.getBecaResolucion()).isEqualTo("RES-2026-123");
                    assertThat(evento.getBecaFecha()).isEqualTo(
                            OffsetDateTime.parse("2026-03-01T00:00:00-03:00"));
                });
    }

    @Test
    void exponeElEstadoDeLaSolicitudParaElPolling() {
        prepararBase();
        when(eventoRepository.findAllByChequeraIdInOrderByCreatedAsc(List.of(CHEQUERA_ID)))
                .thenReturn(List.of());
        when(solicitudRepository.findAllByChequeraIdIn(List.of(CHEQUERA_ID)))
                .thenReturn(List.of(solicitud()));

        AuditoriaEnvio envio = unicoResultado();

        assertThat(envio.getSolicitudEstado()).isEqualTo("ENVIADO");
    }

    @Test
    void dejaLaSolicitudNulaCuandoLaChequeraNoTieneLedger() {
        prepararBase();
        when(eventoRepository.findAllByChequeraIdInOrderByCreatedAsc(List.of(CHEQUERA_ID)))
                .thenReturn(List.of());
        when(solicitudRepository.findAllByChequeraIdIn(List.of(CHEQUERA_ID)))
                .thenReturn(List.of());

        AuditoriaEnvio envio = unicoResultado();

        assertThat(envio.getSolicitudEstado()).isNull();
    }

    private void prepararBase() {
        when(chequeraSerieService.getAllByPersonaIdAndDocumentoId(any(), anyInt()))
                .thenReturn(List.of(serie()));
        when(impresionCabeceraService
                .getAllChequeraImpresionCabeceraByChequera(anyInt(), anyInt(), anyLong()))
                .thenReturn(List.of());
    }

    private AuditoriaEnvio unicoResultado() {
        var resultado = reader.findAll(new AuditoriaEnvioFiltro(new java.math.BigDecimal("1001"), 1, 37, null));
        assertThat(resultado).hasSize(1);
        return resultado.getFirst();
    }

    private static ChequeraSerie serie() {
        return ChequeraSerie.builder()
                .chequeraId(CHEQUERA_ID)
                .facultadId(15)
                .facultad(ChequeraSerieFacultad.builder().facultadId(15).nombre("Facultad de Ingeniería").build())
                .tipoChequeraId(400)
                .tipoChequera(ChequeraSerieTipoChequera.builder().tipoChequeraId(400).nombre("Matrícula").build())
                .chequeraSerieId(SERIE_ID)
                .lectivoId(37)
                .lectivo(ChequeraSerieLectivoDatos.builder().lectivoId(37).nombre("2026").build())
                .geograficaId(1)
                .enviado((byte) 1)
                .build();
    }

    private static EnvioSolicitudEntity solicitud() {
        return EnvioSolicitudEntity.builder()
                .solicitudId(UUID.randomUUID())
                .chequeraId(CHEQUERA_ID)
                .facultadId(15)
                .tipoChequeraId(400)
                .chequeraSerieId(SERIE_ID)
                .lectivoId(37)
                .origen("MANUAL")
                .dedupeKey("CHEQUERA:" + CHEQUERA_ID)
                .estado(EnvioSolicitudEstado.ENVIADO)
                .intentos(1)
                .build();
    }

    private static EnvioEventoEntity evento(EnvioEventoTipo tipo, EnvioSolicitudEstado estado,
                                            Long jobId, int intento) {
        return EnvioEventoEntity.builder()
                .eventoId(UUID.randomUUID())
                .solicitudId(UUID.randomUUID())
                .chequeraId(CHEQUERA_ID)
                .facultadId(15)
                .tipoChequeraId(400)
                .chequeraSerieId(SERIE_ID)
                .lectivoId(37)
                .jobId(jobId)
                .origen(jobId == null ? "MANUAL" : "JOB")
                .tipo(tipo)
                .estado(estado)
                .intento(intento)
                .build();
    }

    private static EnvioJobEntity job(Long jobId, EnvioOperacion operacion) {
        return EnvioJobEntity.builder()
                .jobId(jobId)
                .operacion(operacion)
                .lectivoId(37)
                .facultadId(15)
                .geograficaId(1)
                .usuarioLogin("vtorre")
                .build();
    }

    private static EnvioJobTareaEntity tarea(Long jobId, EnvioTareaEstado estado) {
        return EnvioJobTareaEntity.builder()
                .tareaId(jobId * 100)
                .jobId(jobId)
                .chequeraId(CHEQUERA_ID)
                .facultadId(15)
                .tipoChequeraId(400)
                .chequeraSerieId(SERIE_ID)
                .personaId(java.math.BigDecimal.ONE)
                .documentoId(1)
                .estado(estado)
                .codigo(estado.name())
                .mensaje("resultado " + estado)
                .build();
    }

    private static ChequeraMessageCheck marca(LocalDateTime created) {
        var marca = ChequeraMessageCheck.builder()
                .chequeraMessageCheckId(UUID.randomUUID())
                .facultadId(15)
                .tipoChequeraId(400)
                .chequeraSerieId(SERIE_ID)
                .build();
        marca.setCreated(created);
        return marca;
    }

}
