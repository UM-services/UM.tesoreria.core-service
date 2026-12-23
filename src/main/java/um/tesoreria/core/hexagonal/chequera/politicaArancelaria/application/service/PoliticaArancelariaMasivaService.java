package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.emision.application.service.CuotaReferenciaService;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.exception.PoliticaArancelariaException;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetalleFiltro;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetallePage;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaFiltro;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJob;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJobEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJobTarea;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.PoliticaArancelariaMasivaUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaDetalleRepository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaJobRepository;
import um.tesoreria.core.hexagonal.lectivo.application.service.LectivoService;
import um.tesoreria.core.hexagonal.lectivo.domain.model.Lectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraAltaResumen;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieAltaService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Crea, consulta y cancela corridas masivas de P.A. */
@Service
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaMasivaService implements PoliticaArancelariaMasivaUseCase {

    private final PoliticaArancelariaJobRepository jobRepository;
    private final PoliticaArancelariaDetalleRepository detalleRepository;
    private final ChequeraSerieAltaService chequeraSerieAltaService;
    private final LectivoService lectivoService;
    private final CuotaReferenciaService cuotaReferenciaService;
    private final PoliticaArancelariaCalculoService calculoService;
    private final PoliticaArancelariaMasivaProperties properties;
    private final Clock clock;

    @Override
    @Transactional
    public PoliticaArancelariaJob iniciar(PoliticaArancelariaFiltro filtro, Long usuarioId,
                                          String usuarioLogin) {
        Integer lectivoId = resolverLectivo(filtro.getLectivoId());
        if (jobRepository.existsActive()) {
            throw new PoliticaArancelariaException(PoliticaArancelariaException.CORRIDA_EN_CURSO,
                    "Ya hay una corrida de P.A. pendiente o en proceso");
        }
        cuotaReferenciaService.invalidar();
        calculoService.limpiarCache();

        Map<PersonaKey, PersonaKey> personas = new LinkedHashMap<>();
        List<ChequeraAltaResumen> altas = chequeraSerieAltaService.findAllByLectivoId(lectivoId);
        for (ChequeraAltaResumen alta : altas) {
            if (filtro.getFacultadId() != null
                    && !Objects.equals(filtro.getFacultadId(), alta.getFacultadId())) {
                continue;
            }
            if (filtro.getGeograficaId() != null
                    && !Objects.equals(filtro.getGeograficaId(), alta.getGeograficaId())) {
                continue;
            }
            if (alta.getPersonaId() == null || alta.getDocumentoId() == null) {
                continue;
            }
            PersonaKey key = new PersonaKey(alta.getPersonaId().stripTrailingZeros(), alta.getDocumentoId());
            personas.putIfAbsent(key, key);
        }

        boolean dryRun = filtro.getDryRun() != null ? filtro.getDryRun() : properties.isDryRun();
        PoliticaArancelariaJob job = PoliticaArancelariaJob.builder()
                .lectivoId(lectivoId)
                .facultadId(filtro.getFacultadId())
                .geograficaId(filtro.getGeograficaId())
                .estado(PoliticaArancelariaJobEstado.PENDIENTE)
                .dryRun(dryRun)
                .plazoDias(properties.getPlazoDias())
                .alcanceImportes("SOLO_TERCERO")
                .usarReferencia(true)
                .marcarManual(true)
                .totalTareas(personas.size())
                .tareasPendientes(personas.size())
                .importe3Incremento(BigDecimal.ZERO)
                .usuarioId(usuarioId)
                .usuarioLogin(usuarioLogin)
                .build();

        List<PoliticaArancelariaJobTarea> tareas = personas.values().stream()
                .map(persona -> PoliticaArancelariaJobTarea.builder()
                        .personaId(persona.personaId())
                        .documentoId(persona.documentoId())
                        .estado(PoliticaArancelariaTareaEstado.PENDIENTE)
                        .build())
                .toList();
        return jobRepository.create(job, tareas);
    }

    @Override
    @Transactional
    public void iniciarProgramada() {
        Integer lectivoId = resolverLectivo(null);
        if (jobRepository.existsActive()) {
            log.info("P.A. masiva: hay una corrida activa; no se crea otra");
            return;
        }
        LocalDate hoy = LocalDate.now(clock);
        if (jobRepository.existsRealRunForLectivoSince(lectivoId, hoy.atStartOfDay())) {
            log.info("P.A. masiva: ya se ejecutó una corrida real hoy para el lectivo {}", lectivoId);
            return;
        }
        iniciar(PoliticaArancelariaFiltro.builder().lectivoId(lectivoId).build(), null, "sistema");
    }

    @Override
    @Transactional(readOnly = true)
    public PoliticaArancelariaJob consultar(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new PoliticaArancelariaException(
                        PoliticaArancelariaException.JOB_INEXISTENTE,
                        "No existe la corrida " + jobId));
    }

    @Override
    @Transactional
    public PoliticaArancelariaJob cancelar(Long jobId) {
        PoliticaArancelariaJob job = jobRepository.findWithLockById(jobId)
                .orElseThrow(() -> new PoliticaArancelariaException(
                        PoliticaArancelariaException.JOB_INEXISTENTE,
                        "No existe la corrida " + jobId));
        if (job.getEstado() == PoliticaArancelariaJobEstado.COMPLETADO
                || job.getEstado() == PoliticaArancelariaJobEstado.CANCELADO
                || job.getEstado() == PoliticaArancelariaJobEstado.ERROR) {
            throw new PoliticaArancelariaException(PoliticaArancelariaException.JOB_TERMINAL,
                    "La corrida ya está " + job.getEstado());
        }
        job.setEstado(PoliticaArancelariaJobEstado.CANCELADO);
        job.setFinalizado(OffsetDateTime.now(ZoneOffset.UTC));
        job.setHeartbeat(OffsetDateTime.now(ZoneOffset.UTC));
        return jobRepository.update(job);
    }

    @Override
    @Transactional(readOnly = true)
    public PoliticaArancelariaDetallePage detalle(Long jobId, PoliticaArancelariaDetalleFiltro filtro) {
        consultar(jobId);
        return detalleRepository.findPage(jobId, filtro);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PoliticaArancelariaJob> pendientes() {
        return jobRepository.findPending();
    }

    /** Lectivo corriente resuelto igual que en el arranque de una corrida. */
    @Override
    public Integer lectivoCorriente() {
        return resolverLectivo(null);
    }

    private Integer resolverLectivo(Integer pedido) {
        if (pedido != null) {
            return pedido;
        }
        try {
            return lectivoService.findByFecha(OffsetDateTime.now(clock)).getLectivoId();
        } catch (RuntimeException e) {
            return lectivoService.findLast()
                    .map(Lectivo::getLectivoId)
                    .orElseThrow(() -> new PoliticaArancelariaException(
                            PoliticaArancelariaException.SIN_LECTIVO,
                            "No se pudo resolver el lectivo corriente"));
        }
    }

    private record PersonaKey(BigDecimal personaId, Integer documentoId) {
    }
}
