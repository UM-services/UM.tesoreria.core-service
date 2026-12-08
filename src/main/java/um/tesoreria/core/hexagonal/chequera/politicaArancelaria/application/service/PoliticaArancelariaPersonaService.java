package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.audit.AuditBulkScope;
import um.tesoreria.core.audit.AuditBulkService;
import um.tesoreria.core.audit.BulkContext;
import um.tesoreria.core.hexagonal.chequera.baja.application.service.BajaService;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.entity.BajaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.BorradorChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCalculo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetalle;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaMotivo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaPersonaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.AplicarPoliticaPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaDetalleRepository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.service.PoliticaArancelariaElegibilidad;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextRepository;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.util.CodigoI2of5;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Aplica P.A. a todas las cuotas vencidas de una persona, de cualquier lectivo.
 *
 * <p>Una persona es una transacción. Las cuotas candidatas se releen con lock pesimista y se
 * revalidan antes de escribir. Los errores de una cuota se reportan como omitidos; no abortan la
 * persona. La corrida masiva abre un {@link AuditBulkScope} por tarea para resumir los cambios de
 * {@code chequera_cuota}.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaPersonaService implements AplicarPoliticaPersonaUseCase {

    private static final byte CONTEXTO_ACTIVO = 1;
    private static final byte CONTEXTO_PENDIENTE = 1;

    private final PersonaService personaService;
    private final ChequeraSerieRepository chequeraSerieRepository;
    private final ChequeraCuotaService chequeraCuotaService;
    private final ChequeraCuotaRepository chequeraCuotaRepository;
    private final ChequeraPagoRepository chequeraPagoRepository;
    private final BajaService bajaService;
    private final BorradorChequeraRepository borradorRepository;
    private final PoliticaArancelariaCalculoService calculoService;
    private final UpdateBarrasUseCase updateBarrasUseCase;
    private final PoliticaArancelariaDetalleRepository detalleRepository;
    private final AuditBulkService auditBulkService;
    private final MercadoPagoContextRepository mercadoPagoContextRepository;

    @Override
    @Transactional
    public PoliticaArancelariaPersonaResultado procesar(BigDecimal personaId, Integer documentoId,
                                                         PoliticaArancelariaContexto contexto) {
        if (contexto.jobId() == null) {
            return procesarInterno(personaId, documentoId, contexto);
        }
        String bulkId = "politica-job-" + contexto.jobId();
        try (AuditBulkScope ignored = auditBulkService.begin(BulkContext.chunk(
                "politica-arancelaria", contexto.lectivoId(), null, bulkId,
                contexto.tareaId() == null ? 0 : contexto.tareaId().intValue(), 0))) {
            return procesarInterno(personaId, documentoId, contexto);
        }
    }

    private PoliticaArancelariaPersonaResultado procesarInterno(BigDecimal personaId, Integer documentoId,
                                                                PoliticaArancelariaContexto contexto) {
        PoliticaArancelariaPersonaResultado resultado = PoliticaArancelariaPersonaResultado.builder()
                .personaId(personaId)
                .documentoId(documentoId)
                .dryRun(contexto.dryRun())
                .build();

        List<Integer> documentos = documentoId != null
                ? List.of(documentoId)
                : resolverDocumentos(personaId);

        for (Integer documento : documentos) {
            procesarDocumento(personaId, documento, contexto, resultado);
        }

        marcarContextosPendientes(resultado, contexto);
        persistirDetalles(resultado, contexto);
        return resultado;
    }

    /**
     * Deja marcados con {@code changed = 1} los contextos de las cuotas que la P.A. acaba de
     * modificar. Si la cuota corregida no tenía contexto activo, lo crea con el par nuevo y
     * pendiente: el barrido diario crea la preferencia y la deja consistente.
     *
     * <p>Es la red de reintento: si la actualización de la preferencia falla, el contexto queda
     * pendiente y el barrido (o el on-demand) lo vuelve a tomar.</p>
     */
    private void marcarContextosPendientes(PoliticaArancelariaPersonaResultado resultado,
                                           PoliticaArancelariaContexto contexto) {
        if (contexto.dryRun()) {
            return;
        }
        Map<Long, PoliticaArancelariaResultado> detallesOk = resultado.getDetalles().stream()
                .filter(detalle -> detalle.getEstado() == PoliticaArancelariaTareaEstado.OK)
                .filter(detalle -> detalle.getChequeraCuotaId() != null)
                .collect(Collectors.toMap(PoliticaArancelariaResultado::getChequeraCuotaId,
                        detalle -> detalle, (primero, repetido) -> primero, LinkedHashMap::new));
        if (detallesOk.isEmpty()) {
            return;
        }

        var activos = mercadoPagoContextRepository.findAllByChequeraCuotaIdInAndActivo(
                new ArrayList<>(detallesOk.keySet()), CONTEXTO_ACTIVO);
        Set<Long> conContexto = new HashSet<>();
        List<MercadoPagoContext> aGuardar = new ArrayList<>();
        for (var activo : activos) {
            conContexto.add(activo.getChequeraCuotaId());
            if (!Byte.valueOf(CONTEXTO_PENDIENTE).equals(activo.getChanged())) {
                activo.setChanged(CONTEXTO_PENDIENTE);
                aGuardar.add(activo);
            }
        }
        for (var detalle : detallesOk.values()) {
            if (conContexto.contains(detalle.getChequeraCuotaId())
                    || detalle.getVencimiento3Despues() == null
                    || detalle.getImporte3Despues() == null) {
                continue;
            }
            aGuardar.add(MercadoPagoContext.builder()
                    .chequeraCuotaId(detalle.getChequeraCuotaId())
                    .fechaVencimiento(detalle.getVencimiento3Despues())
                    .importe(detalle.getImporte3Despues())
                    .changed(CONTEXTO_PENDIENTE)
                    .activo(CONTEXTO_ACTIVO)
                    .importePagado(BigDecimal.ZERO)
                    .build());
        }
        if (!aGuardar.isEmpty()) {
            mercadoPagoContextRepository.saveAll(aGuardar);
        }
    }

    private void procesarDocumento(BigDecimal personaId, Integer documentoId,
                                   PoliticaArancelariaContexto contexto,
                                   PoliticaArancelariaPersonaResultado resultado) {
        List<ChequeraSerie> series = chequeraSerieRepository
                .findPoliticaByPersonaIdAndDocumentoId(personaId, documentoId);
        if (series.isEmpty()) {
            return;
        }

        Set<Long> chequeraIds = series.stream()
                .map(ChequeraSerie::getChequeraId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(HashSet::new));
        Set<Long> conBaja = chequeraIds.isEmpty() ? Set.of()
                : bajaService.findAllByChequeraIdIn(new ArrayList<>(chequeraIds)).stream()
                .map(BajaEntity::getChequeraId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Integer, Set<Long>> conBorrador = series.stream()
                .filter(serie -> serie.getFacultadId() != null && serie.getChequeraSerieId() != null)
                .collect(Collectors.groupingBy(ChequeraSerie::getFacultadId,
                        Collectors.mapping(ChequeraSerie::getChequeraSerieId, Collectors.toSet())))
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey,
                        entry -> borradorRepository.findSeriesConBorradorAbierto(
                                entry.getKey(), entry.getValue())));

        List<ChequeraSerie> procesables = new ArrayList<>();
        for (ChequeraSerie serie : series) {
            if (esBaja(serie, conBaja)) {
                omitirSerie(resultado, serie, documentoId, PoliticaArancelariaMotivo.CHEQUERA_DE_BAJA);
                continue;
            }
            if (serie.getLectivoId() != null && contexto.lectivoId() != null
                    && serie.getLectivoId() > contexto.lectivoId()) {
                omitirSerie(resultado, serie, documentoId, PoliticaArancelariaMotivo.LECTIVO_FUTURO);
                continue;
            }
            if (serie.getAlternativaId() == null) {
                omitirSerie(resultado, serie, documentoId, PoliticaArancelariaMotivo.SIN_ALTERNATIVA);
                continue;
            }
            if (conBorrador.getOrDefault(serie.getFacultadId(), Set.of())
                    .contains(serie.getChequeraSerieId())) {
                omitirSerie(resultado, serie, documentoId, PoliticaArancelariaMotivo.BORRADOR_ABIERTO);
                continue;
            }
            procesables.add(serie);
        }

        Map<GrupoKey, List<ChequeraSerie>> grupos = procesables.stream()
                .collect(Collectors.groupingBy(
                        serie -> new GrupoKey(serie.getFacultadId(), serie.getTipoChequeraId(),
                                serie.getAlternativaId()),
                        LinkedHashMap::new, Collectors.toList()));

        for (Map.Entry<GrupoKey, List<ChequeraSerie>> entry : grupos.entrySet()) {
            GrupoKey grupo = entry.getKey();
            List<Long> serieIds = entry.getValue().stream()
                    .map(ChequeraSerie::getChequeraSerieId)
                    .filter(Objects::nonNull)
                    .toList();
            if (serieIds.isEmpty()) {
                continue;
            }
            List<ChequeraCuota> cuotasGrupo = chequeraCuotaRepository.findAllPoliticaBySeries(
                    grupo.facultadId(), grupo.tipoChequeraId(), serieIds, grupo.alternativaId());
            Set<String> cuotasConPago = chequeraPagoRepository.findCuotaKeysBySeries(
                    grupo.facultadId(), grupo.tipoChequeraId(), serieIds);
            Map<Long, List<ChequeraCuota>> cuotasPorSerie = cuotasGrupo.stream()
                    .collect(Collectors.groupingBy(ChequeraCuota::getChequeraSerieId));

            for (ChequeraSerie serie : entry.getValue()) {
                List<ChequeraCuota> cuotas = cuotasPorSerie.getOrDefault(
                        serie.getChequeraSerieId(), List.of());
                List<ChequeraCuota> cambiadas = new ArrayList<>();
                for (ChequeraCuota cuota : cuotas) {
                    if (!PoliticaArancelariaElegibilidad.esCandidata(cuota, contexto.hoy())) {
                        continue;
                    }
                    PoliticaArancelariaResultado detalle = procesarCuota(serie, cuota, cuotas,
                            cuotasConPago, documentoId, contexto, cambiadas);
                    resultado.getDetalles().add(detalle);
                    acumular(resultado, detalle);
                }
                if (!cambiadas.isEmpty()) {
                    chequeraCuotaService.saveAll(cambiadas);
                }
            }
        }
    }

    private PoliticaArancelariaResultado procesarCuota(ChequeraSerie serie, ChequeraCuota candidata,
                                                       List<ChequeraCuota> cuotas,
                                                       Set<String> cuotasConPago, Integer documentoId,
                                                       PoliticaArancelariaContexto contexto,
                                                       List<ChequeraCuota> cambiadas) {
        ChequeraCuota cuota;
        try {
            cuota = contexto.dryRun()
                    ? chequeraCuotaService.findByChequeraCuotaId(candidata.getChequeraCuotaId())
                    : chequeraCuotaRepository.findByChequeraCuotaIdForUpdate(candidata.getChequeraCuotaId())
                    .orElseThrow(() -> new IllegalStateException("No existe la cuota "
                            + candidata.getChequeraCuotaId()));
        } catch (RuntimeException e) {
            return omitida(candidata, documentoId, PoliticaArancelariaMotivo.SIN_SERIE);
        }

        if (!PoliticaArancelariaElegibilidad.esCandidata(cuota, contexto.hoy())) {
            return omitida(cuota, documentoId, PoliticaArancelariaMotivo.PAGADA_ENTRE_SELECCION_Y_UPDATE);
        }
        if (cuotasConPago.contains(cuota.cuotaKey())) {
            return omitida(cuota, documentoId, PoliticaArancelariaMotivo.CON_PAGO_REGISTRADO);
        }
        if (!PoliticaArancelariaElegibilidad.fechasOrdenadas(cuota)
                || !PoliticaArancelariaElegibilidad.importesBaseOrdenados(cuota)) {
            return omitida(cuota, documentoId, PoliticaArancelariaMotivo.CUOTA_INCONSISTENTE);
        }

        PoliticaArancelariaCalculo calculo;
        try {
            calculo = calculoService.calcular(cuota, serie, cuotas, contexto);
        } catch (RuntimeException e) {
            log.warn("P.A. - cuota {} no se pudo calcular: {}", cuota.cuotaKey(), e.getMessage());
            return omitida(cuota, documentoId, PoliticaArancelariaMotivo.ERROR_CALCULO);
        }

        if (calculo.vencimiento3Propuesto().isBefore(cuota.getVencimiento2())) {
            return omitida(cuota, documentoId, PoliticaArancelariaMotivo.TERCER_VENCIMIENTO_NO_POSTERIOR);
        }
        if (cuota.getImporte2() != null && calculo.importe3Propuesto().compareTo(cuota.getImporte2()) < 0) {
            return omitida(cuota, documentoId, PoliticaArancelariaMotivo.CUOTA_INCONSISTENTE);
        }

        PoliticaArancelariaResultado resultado = antesDespues(cuota, documentoId, calculo, contexto);
        if (contexto.dryRun()) {
            return resultado;
        }

        cuota.setImporte3(calculo.importe3Propuesto());
        cuota.setVencimiento3(calculo.vencimiento3Propuesto());
        if (contexto.marcarManual()) {
            cuota.setManual((byte) 1);
        }
        try {
            String codigo = updateBarrasUseCase.calculateCodigoBarras(cuota);
            cuota.setCodigoBarras(codigo);
            cuota.setI2Of5(CodigoI2of5.codificar(codigo));
            resultado.setCodigoBarras(codigo);
        } catch (RuntimeException e) {
            log.warn("P.A. - cuota {} no pudo recalcular el código de barras: {}",
                    cuota.cuotaKey(), e.getMessage());
            // El resultado ya guarda el antes real; se marca omitida y no se persiste el cambio.
            resultado.setEstado(PoliticaArancelariaTareaEstado.OMITIDA);
            resultado.setMotivo(PoliticaArancelariaMotivo.CODIGO_BARRAS_INVALIDO);
            return resultado;
        }

        cambiadas.add(cuota);
        return resultado;
    }

    private PoliticaArancelariaResultado antesDespues(ChequeraCuota cuota, Integer documentoId,
                                                      PoliticaArancelariaCalculo calculo,
                                                      PoliticaArancelariaContexto contexto) {
        Byte manualDespues = contexto.marcarManual() ? (byte) 1 : cuota.getManual();
        return PoliticaArancelariaResultado.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .cuotaKey(cuota.cuotaKey())
                .facultadId(cuota.getFacultadId())
                .tipoChequeraId(cuota.getTipoChequeraId())
                .chequeraSerieId(cuota.getChequeraSerieId())
                .productoId(cuota.getProductoId())
                .alternativaId(cuota.getAlternativaId())
                .cuotaId(cuota.getCuotaId())
                .mes(cuota.getMes())
                .anho(cuota.getAnho())
                .documentoId(documentoId)
                .estado(PoliticaArancelariaTareaEstado.OK)
                .importe3Antes(cuota.getImporte3())
                .importe3Despues(calculo.importe3Propuesto())
                .vencimiento3Antes(cuota.getVencimiento3())
                .vencimiento3Despues(calculo.vencimiento3Propuesto())
                .manualAntes(cuota.getManual())
                .manualDespues(manualDespues)
                .referenciaKey(calculo.referenciaKey())
                .regla(calculo.regla())
                .valorReferencia(calculo.valorReferencia())
                .build();
    }

    private PoliticaArancelariaResultado omitida(ChequeraCuota cuota, Integer documentoId,
                                                 PoliticaArancelariaMotivo motivo) {
        return PoliticaArancelariaResultado.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .cuotaKey(cuota.cuotaKey())
                .facultadId(cuota.getFacultadId())
                .tipoChequeraId(cuota.getTipoChequeraId())
                .chequeraSerieId(cuota.getChequeraSerieId())
                .productoId(cuota.getProductoId())
                .alternativaId(cuota.getAlternativaId())
                .cuotaId(cuota.getCuotaId())
                .mes(cuota.getMes())
                .anho(cuota.getAnho())
                .documentoId(documentoId)
                .estado(PoliticaArancelariaTareaEstado.OMITIDA)
                .motivo(motivo)
                .importe3Antes(cuota.getImporte3())
                .vencimiento3Antes(cuota.getVencimiento3())
                .manualAntes(cuota.getManual())
                .build();
    }

    private void omitirSerie(PoliticaArancelariaPersonaResultado resultado, ChequeraSerie serie,
                             Integer documentoId, PoliticaArancelariaMotivo motivo) {
        resultado.setSeriesOmitidas(resultado.getSeriesOmitidas() + 1);
        resultado.getDetalles().add(PoliticaArancelariaResultado.builder()
                .facultadId(serie.getFacultadId())
                .tipoChequeraId(serie.getTipoChequeraId())
                .chequeraSerieId(serie.getChequeraSerieId())
                .documentoId(documentoId)
                .estado(PoliticaArancelariaTareaEstado.OMITIDA)
                .motivo(motivo)
                .referenciaKey("serie:" + serie.getFacultadId() + "." + serie.getTipoChequeraId()
                        + "." + serie.getChequeraSerieId())
                .build());
    }

    private void acumular(PoliticaArancelariaPersonaResultado resultado,
                          PoliticaArancelariaResultado detalle) {
        resultado.setCuotasEvaluadas(resultado.getCuotasEvaluadas() + 1);
        if (detalle.getEstado() == PoliticaArancelariaTareaEstado.OK) {
            resultado.setCuotasActualizadas(resultado.getCuotasActualizadas() + 1);
            BigDecimal antes = detalle.getImporte3Antes() == null ? BigDecimal.ZERO : detalle.getImporte3Antes();
            BigDecimal despues = detalle.getImporte3Despues() == null ? BigDecimal.ZERO : detalle.getImporte3Despues();
            resultado.setImporte3Incremento(resultado.getImporte3Incremento()
                    .add(despues.subtract(antes)));
        } else if (detalle.getEstado() == PoliticaArancelariaTareaEstado.ERROR) {
            resultado.setCuotasError(resultado.getCuotasError() + 1);
        } else {
            resultado.setCuotasOmitidas(resultado.getCuotasOmitidas() + 1);
        }
    }

    private void persistirDetalles(PoliticaArancelariaPersonaResultado resultado,
                                   PoliticaArancelariaContexto contexto) {
        if (contexto.jobId() == null || resultado.getDetalles().isEmpty()) {
            return;
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        List<PoliticaArancelariaDetalle> detalles = resultado.getDetalles().stream()
                .map(item -> PoliticaArancelariaDetalle.builder()
                        .jobId(contexto.jobId())
                        .tareaId(contexto.tareaId())
                        .chequeraCuotaId(item.getChequeraCuotaId())
                        .cuotaKey(item.getCuotaKey())
                        .personaId(resultado.getPersonaId())
                        .documentoId(item.getDocumentoId() != null
                                ? item.getDocumentoId() : resultado.getDocumentoId())
                        .estado(item.getEstado())
                        .motivo(item.getMotivo())
                        .importe3Antes(item.getImporte3Antes())
                        .importe3Despues(item.getImporte3Despues())
                        .vencimiento3Antes(item.getVencimiento3Antes())
                        .vencimiento3Despues(item.getVencimiento3Despues())
                        .manualAntes(item.getManualAntes())
                        .manualDespues(item.getManualDespues())
                        .referenciaKey(item.getReferenciaKey())
                        .regla(item.getRegla())
                        .valorReferencia(item.getValorReferencia())
                        .created(now)
                        .build())
                .toList();
        detalleRepository.saveAll(detalles);
    }

    private List<Integer> resolverDocumentos(BigDecimal personaId) {
        return personaService.findAllByNumeroDocumento(personaId).stream()
                .map(Persona::getDocumentoId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private boolean esBaja(ChequeraSerie serie, Set<Long> conBaja) {
        if (serie.getChequeraId() != null) {
            return conBaja.contains(serie.getChequeraId());
        }
        return bajaService.findDatosByUnique(serie.getFacultadId(), serie.getTipoChequeraId(),
                serie.getChequeraSerieId()).isPresent();
    }

    private record GrupoKey(Integer facultadId, Integer tipoChequeraId, Integer alternativaId) {
    }
}
