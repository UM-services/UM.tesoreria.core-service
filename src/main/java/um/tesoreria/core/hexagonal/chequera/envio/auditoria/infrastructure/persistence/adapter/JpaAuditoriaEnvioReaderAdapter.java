package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaCuota;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvio;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvioFiltro;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEvento;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEventoTipo;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.ports.out.AuditoriaEnvioReader;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioOperacion;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitudEstado;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioEventoEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioJobEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioJobTareaEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioSolicitudEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioEventoRepository;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioJobRepository;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioJobTareaRepository;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioSolicitudRepository;
import um.tesoreria.core.hexagonal.personas.domicilio.application.service.DomicilioService;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.ports.out.ChequeraMessageCheckRepository;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.ChequeraMessageCheck;
import um.tesoreria.core.hexagonal.chequera.impresion.application.service.ChequeraImpresionCabeceraService;
import um.tesoreria.core.hexagonal.chequera.impresion.application.service.ChequeraImpresionDetalleService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Lee el historial de una chequera combinando las fuentes existentes:
 *
 * <ul>
 *   <li>{@code chequera_envio_evento} (bitácora append-only: cada intento con su resultado);</li>
 *   <li>ledger {@code chequera_envio_solicitud} (estado actual; se usa como respaldo cuando la
 *       chequera todavía no tiene bitácora);</li>
 *   <li>{@code chequera_envio_job_tarea} + {@code chequera_envio_job} (intentos históricos del
 *       masivo, sólo {@code MAILING} y sólo de jobs sin bitácora);</li>
 *   <li>{@code chequera_message_check} (confirmaciones, agrupadas por día);</li>
 *   <li>{@code chequera_c_impresion} / {@code chequera_d_impresion} (copia de lo impreso/emitido).</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JpaAuditoriaEnvioReaderAdapter implements AuditoriaEnvioReader {

    private static final int DOCUMENTO_POR_DEFECTO = 1;

    private final ChequeraSerieService chequeraSerieService;
    private final DomicilioService domicilioService;
    private final JpaEnvioSolicitudRepository solicitudRepository;
    private final JpaEnvioEventoRepository eventoRepository;
    private final JpaEnvioJobRepository jobRepository;
    private final JpaEnvioJobTareaRepository tareaRepository;
    private final ChequeraMessageCheckRepository messageCheckRepository;
    private final ChequeraImpresionCabeceraService impresionCabeceraService;
    private final ChequeraImpresionDetalleService impresionDetalleService;

    @Override
    public List<AuditoriaEnvio> findAll(AuditoriaEnvioFiltro filtro) {
        int documentoId = filtro.documentoId() == null ? DOCUMENTO_POR_DEFECTO : filtro.documentoId();
        // Un documento tiene pocas series: se filtra en memoria por lectivo y sede.
        List<ChequeraSerie> series = chequeraSerieService.findAllByPersonaIdAndDocumentoId(filtro.personaId(),
                documentoId, Sort.by(Sort.Direction.DESC, "lectivoId"));
        if (filtro.lectivoId() != null) {
            series = series.stream()
                    .filter(serie -> Objects.equals(serie.getLectivoId(), filtro.lectivoId()))
                    .toList();
        }
        if (filtro.geograficaId() != null) {
            series = series.stream()
                    .filter(serie -> Objects.equals(serie.getGeograficaId(), filtro.geograficaId()))
                    .toList();
        }
        if (series.isEmpty()) {
            return List.of();
        }

        List<Long> chequeraIds = series.stream().map(ChequeraSerie::getChequeraId)
                .filter(Objects::nonNull).toList();
        List<Long> serieIds = series.stream().map(ChequeraSerie::getChequeraSerieId)
                .filter(Objects::nonNull).toList();

        List<EnvioSolicitudEntity> solicitudes = chequeraIds.isEmpty() ? List.of()
                : solicitudRepository.findAllByChequeraIdIn(chequeraIds);
        List<EnvioEventoEntity> bitacora = chequeraIds.isEmpty() ? List.of()
                : eventoRepository.findAllByChequeraIdInOrderByCreatedAsc(chequeraIds);
        List<EnvioJobTareaEntity> tareas = chequeraIds.isEmpty() ? List.of()
                : tareaRepository.findAllByChequeraIdIn(chequeraIds);
        List<Long> jobIds = tareas.stream().map(EnvioJobTareaEntity::getJobId)
                .filter(Objects::nonNull).distinct().toList();
        List<EnvioJobEntity> jobs = jobIds.isEmpty() ? List.of() : jobRepository.findAllByJobIdIn(jobIds);
        List<ChequeraMessageCheck> marcas = serieIds.isEmpty() ? List.of()
                : messageCheckRepository.findAllByChequeraSerieIdIn(serieIds);

        Map<Long, EnvioJobEntity> jobsById = jobs.stream()
                .collect(Collectors.toMap(EnvioJobEntity::getJobId, job -> job, (a, b) -> a));
        Map<Long, List<EnvioSolicitudEntity>> solicitudesPorChequera = solicitudes.stream()
                .collect(Collectors.groupingBy(EnvioSolicitudEntity::getChequeraId));
        Map<Long, List<EnvioEventoEntity>> bitacoraPorChequera = bitacora.stream()
                .collect(Collectors.groupingBy(EnvioEventoEntity::getChequeraId));
        Map<Long, List<EnvioJobTareaEntity>> tareasPorChequera = tareas.stream()
                .collect(Collectors.groupingBy(EnvioJobTareaEntity::getChequeraId));
        Map<Long, List<ChequeraMessageCheck>> marcasPorSerie = marcas.stream()
                .filter(marca -> marca.getChequeraSerieId() != null)
                .collect(Collectors.groupingBy(ChequeraMessageCheck::getChequeraSerieId));

        List<AuditoriaEnvio> resultado = new ArrayList<>();
        for (ChequeraSerie serie : series) {
            resultado.add(aAuditoria(serie,
                    solicitudesPorChequera.getOrDefault(serie.getChequeraId(), List.of()).stream()
                            .findFirst().orElse(null),
                    bitacoraPorChequera.getOrDefault(serie.getChequeraId(), List.of()),
                    tareasPorChequera.getOrDefault(serie.getChequeraId(), List.of()),
                    jobsById,
                    marcasPorSerie.getOrDefault(serie.getChequeraSerieId(), List.of())));
        }
        return resultado;
    }

    private AuditoriaEnvio aAuditoria(ChequeraSerie serie, EnvioSolicitudEntity solicitud,
                                      List<EnvioEventoEntity> bitacora,
                                      List<EnvioJobTareaEntity> tareas, Map<Long, EnvioJobEntity> jobsById,
                                      List<ChequeraMessageCheck> marcas) {
        List<AuditoriaEvento> eventos = new ArrayList<>();
        eventos.addAll(eventosDeBitacora(bitacora, jobsById));
        Set<Long> jobsConBitacora = bitacora.stream().map(EnvioEventoEntity::getJobId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        eventos.addAll(eventosDeTareas(tareas, jobsById, jobsConBitacora));
        if (solicitud != null && bitacora.isEmpty()) {
            // Ledger anterior a la bitácora: no hay intentos, se muestra el estado actual.
            eventos.add(eventoDeSolicitud(solicitud, jobsById));
        }
        eventos.addAll(eventosDeImpresiones(serie));
        eventos.addAll(eventosDeControl(marcas));
        eventos.sort(Comparator.comparing(AuditoriaEvento::getFecha,
                Comparator.nullsLast(Comparator.reverseOrder())));

        return AuditoriaEnvio.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(serie.getFacultadId())
                .facultadNombre(serie.getFacultad() == null ? null : serie.getFacultad().getNombre())
                .tipoChequeraId(serie.getTipoChequeraId())
                .chequeraSerieId(serie.getChequeraSerieId())
                .lectivoId(serie.getLectivoId())
                .lectivoNombre(serie.getLectivo() == null ? null : serie.getLectivo().getNombre())
                .geograficaId(serie.getGeograficaId())
                .tipoChequera(serie.getTipoChequera() == null ? null : serie.getTipoChequera().getNombre())
                .personaNombre(nombrePersona(serie))
                .enviado(serie.getEnviado() != null && serie.getEnviado() != 0)
                .estado(estado(serie, solicitud))
                .solicitudEstado(solicitud == null || solicitud.getEstado() == null
                        ? null : solicitud.getEstado().name())
                .ultimoEnvio(solicitud == null ? null : solicitud.getEnviadoAt())
                .destinatarios(destinatarios(serie.getPersonaId()))
                .eventos(eventos)
                .build();
    }

    /**
     * Bitácora append-only: un evento por transición del ledger. Es la fuente de los intentos
     * (solicitud, reenvío, enviado, fallido, omitido) con su resultado y el operador que lo pidió.
     */
    private List<AuditoriaEvento> eventosDeBitacora(List<EnvioEventoEntity> bitacora,
                                                    Map<Long, EnvioJobEntity> jobsById) {
        return bitacora.stream().map(evento -> {
            EnvioJobEntity job = evento.getJobId() == null ? null : jobsById.get(evento.getJobId());
            String operador = evento.getOperador() != null
                    ? evento.getOperador()
                    : (job == null ? null : job.getUsuarioLogin());
            return AuditoriaEvento.builder()
                    .tipo(AuditoriaEventoTipo.ENVIO)
                    .subtipo(evento.getTipo() == null ? null : evento.getTipo().name())
                    .fecha(aOffsetDateTime(evento.getCreated()))
                    .estado(evento.getEstado() == null ? null : evento.getEstado().name())
                    .origen(evento.getOrigen())
                    .jobId(evento.getJobId())
                    .operador(operador)
                    .intentos(evento.getIntento())
                    .mensaje(evento.getMensaje())
                    .build();
        }).toList();
    }

    /**
     * Intentos históricos del masivo (previos a la bitácora). Sólo {@code MAILING} y sólo jobs que
     * no tengan eventos: los envíos nuevos se muestran desde {@code chequera_envio_evento} y no se
     * duplican. Las tareas de {@code EXTENDER_DEBITOS} no son envíos y no se muestran acá.
     */
    private List<AuditoriaEvento> eventosDeTareas(List<EnvioJobTareaEntity> tareas,
                                                  Map<Long, EnvioJobEntity> jobsById,
                                                  Set<Long> jobsConBitacora) {
        return tareas.stream()
                .filter(tarea -> tarea.getJobId() != null && !jobsConBitacora.contains(tarea.getJobId()))
                .filter(tarea -> {
                    EnvioJobEntity job = jobsById.get(tarea.getJobId());
                    return job != null && job.getOperacion() == EnvioOperacion.MAILING;
                })
                .map(tarea -> {
                    EnvioJobEntity job = jobsById.get(tarea.getJobId());
                    String mensaje = tarea.getMensaje() == null || tarea.getMensaje().isBlank()
                            ? tarea.getCodigo() : tarea.getMensaje();
                    return AuditoriaEvento.builder()
                            .tipo(AuditoriaEventoTipo.ENVIO)
                            .fecha(tarea.getFinalizado())
                            .estado(tarea.getEstado() == null ? null : tarea.getEstado().name())
                            .origen("JOB")
                            .jobId(tarea.getJobId())
                            .operador(job == null ? null : job.getUsuarioLogin())
                            .mensaje(mensaje)
                            .build();
                }).toList();
    }

    /** Estado actual del ledger (la solicitud es única por chequera). */
    private AuditoriaEvento eventoDeSolicitud(EnvioSolicitudEntity solicitud, Map<Long, EnvioJobEntity> jobsById) {
        EnvioJobEntity job = solicitud.getJobId() == null ? null : jobsById.get(solicitud.getJobId());
        return AuditoriaEvento.builder()
                .tipo(AuditoriaEventoTipo.ENVIO)
                .fecha(fechaSolicitud(solicitud))
                .estado(solicitud.getEstado() == null ? null : solicitud.getEstado().name())
                .origen(solicitud.getOrigen())
                .jobId(solicitud.getJobId())
                .operador(job == null ? null : job.getUsuarioLogin())
                .intentos(solicitud.getIntentos())
                .mensaje(solicitud.getUltimoError())
                .build();
    }

    private OffsetDateTime fechaSolicitud(EnvioSolicitudEntity solicitud) {
        // Un reenvío deja la solicitud en PENDIENTE conservando enviadoAt del envío anterior:
        // la fecha del evento debe ser la del intento actual, no la del envío que se está repitiendo.
        if (solicitud.getEstado() == EnvioSolicitudEstado.ENVIADO && solicitud.getEnviadoAt() != null) {
            return solicitud.getEnviadoAt();
        }
        LocalDateTime fecha = solicitud.getUpdated() != null ? solicitud.getUpdated() : solicitud.getCreated();
        return aOffsetDateTime(fecha);
    }

    /** Copia de lo impreso/emitido: cabecera + cuotas del momento. */
    private List<AuditoriaEvento> eventosDeImpresiones(ChequeraSerie serie) {
        List<ChequeraImpresionCabecera> cabeceras = impresionCabeceraService
                .findAllByChequera(serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId());
        if (cabeceras.isEmpty()) {
            return List.of();
        }
        List<Long> cabeceraIds = cabeceras.stream().map(ChequeraImpresionCabecera::getChequeraImpresionCabeceraId)
                .toList();
        Map<Long, List<ChequeraImpresionDetalle>> detallesPorCabecera = impresionDetalleService
                .findAllByChequeraImpresionCabeceraIdIn(cabeceraIds).stream()
                .collect(Collectors.groupingBy(ChequeraImpresionDetalle::getChequeraImpresionCabeceraId));
        return cabeceras.stream().map(cabecera -> AuditoriaEvento.builder()
                .tipo(AuditoriaEventoTipo.IMPRESION)
                .fecha(cabecera.getFecha())
                .operador(cabecera.getUsuarioId())
                .referenciaId(cabecera.getChequeraImpresionCabeceraId())
                .becaPorcentaje(cabecera.getBecaPorcentaje())
                .becaResolucion(cabecera.getBecaResolucion())
                .becaFecha(cabecera.getBecaFecha())
                .cuotas(aCuotas(detallesPorCabecera.getOrDefault(cabecera.getChequeraImpresionCabeceraId(),
                        List.of())))
                .build()).toList();
    }

    private List<AuditoriaCuota> aCuotas(List<ChequeraImpresionDetalle> detalles) {
        return detalles.stream().map(detalle -> AuditoriaCuota.builder()
                .productoId(detalle.getProductoId())
                .alternativaId(detalle.getAlternativaId())
                .cuotaId(detalle.getCuotaId())
                .titulo(detalle.getTitulo())
                .mes(detalle.getMes())
                .anio(detalle.getAnho())
                .cuotas(detalle.getCuotas())
                .total(detalle.getTotal())
                .vencimiento1(detalle.getVencimiento1())
                .importe1(detalle.getImporte1())
                .vencimiento2(detalle.getVencimiento2())
                .importe2(detalle.getImporte2())
                .vencimiento3(detalle.getVencimiento3())
                .importe3(detalle.getImporte3())
                .build()).toList();
    }

    /** Confirmaciones del sender agrupadas por día: el reintento histórico genera muchas marcas. */
    private List<AuditoriaEvento> eventosDeControl(List<ChequeraMessageCheck> marcas) {
        Map<LocalDate, List<ChequeraMessageCheck>> porDia = marcas.stream()
                .filter(marca -> marca.getCreated() != null)
                .collect(Collectors.groupingBy(marca -> marca.getCreated().toLocalDate()));
        return porDia.values().stream().map(lista -> {
            List<LocalDateTime> fechas = lista.stream().map(ChequeraMessageCheck::getCreated).sorted().toList();
            return AuditoriaEvento.builder()
                    .tipo(AuditoriaEventoTipo.CONTROL)
                    .fecha(aOffsetDateTime(fechas.getFirst()))
                    .fechaHasta(aOffsetDateTime(fechas.getLast()))
                    .cantidad(lista.size())
                    .build();
        }).toList();
    }

    private String estado(ChequeraSerie serie, EnvioSolicitudEntity solicitud) {
        if (serie.getEnviado() != null && serie.getEnviado() != 0) {
            return "ENVIADA";
        }
        if (solicitud == null || solicitud.getEstado() == null) {
            return "PENDIENTE";
        }
        return switch (solicitud.getEstado()) {
            case FALLIDO -> "FALLIDA";
            case OMITIDA, SIN_CORREOS, SIN_CUOTAS, RETENIDA -> "OMITIDA";
            case ENVIANDO -> "EN_PROCESO";
            case ENVIADO -> "ENVIADA";
            case PENDIENTE -> "PENDIENTE";
        };
    }

    private String nombrePersona(ChequeraSerie serie) {
        if (serie.getPersona() == null) {
            return null;
        }
        String apellido = serie.getPersona().getApellido();
        String nombre = serie.getPersona().getNombre();
        if (apellido == null && nombre == null) {
            return null;
        }
        if (apellido == null) {
            return nombre;
        }
        return nombre == null ? apellido : apellido + ", " + nombre;
    }

    private List<String> destinatarios(BigDecimal personaId) {
        if (personaId == null) {
            return List.of();
        }
        return domicilioService.findFirstByPersonaId(personaId)
                .map(domicilio -> {
                    List<String> correos = new ArrayList<>();
                    if (domicilio.getEmailPersonal() != null && !domicilio.getEmailPersonal().isBlank()) {
                        correos.add(domicilio.getEmailPersonal());
                    }
                    if (domicilio.getEmailInstitucional() != null
                            && !domicilio.getEmailInstitucional().isBlank()) {
                        correos.add(domicilio.getEmailInstitucional());
                    }
                    return correos;
                })
                .orElseGet(List::of);
    }

    private static OffsetDateTime aOffsetDateTime(LocalDateTime fecha) {
        return fecha == null ? null : fecha.atZone(ZoneId.systemDefault()).toOffsetDateTime();
    }

}
