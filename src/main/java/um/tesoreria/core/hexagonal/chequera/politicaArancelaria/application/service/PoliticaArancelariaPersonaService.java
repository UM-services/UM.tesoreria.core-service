package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.audit.AuditBulkScope;
import um.tesoreria.core.audit.AuditBulkService;
import um.tesoreria.core.audit.BulkContext;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCalculo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContextoMercadoPago;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetalle;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaMotivo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaPersonaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSerie;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.AplicarPoliticaPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCuotaGateway;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaDetalleRepository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaProcesoGateway;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaSerieGateway;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.service.PoliticaArancelariaElegibilidad;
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

    private final PoliticaArancelariaProcesoGateway procesoGateway;
    private final PoliticaArancelariaSerieGateway serieGateway;
    private final PoliticaArancelariaCuotaGateway cuotaGateway;
    private final PoliticaArancelariaCalculoService calculoService;
    private final PoliticaArancelariaDetalleRepository detalleRepository;
    private final AuditBulkService auditBulkService;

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

        Set<Long> conContexto = procesoGateway.marcarContextosPendientes(
                new ArrayList<>(detallesOk.keySet()));
        List<PoliticaArancelariaContextoMercadoPago> aGuardar = new ArrayList<>();
        for (var detalle : detallesOk.values()) {
            if (conContexto.contains(detalle.getChequeraCuotaId())
                    || detalle.getVencimiento3Despues() == null
                    || detalle.getImporte3Despues() == null) {
                continue;
            }
            aGuardar.add(PoliticaArancelariaContextoMercadoPago.builder()
                    .chequeraCuotaId(detalle.getChequeraCuotaId())
                    .fechaVencimiento(detalle.getVencimiento3Despues())
                    .importe(detalle.getImporte3Despues())
                    .changed(CONTEXTO_PENDIENTE)
                    .activo(CONTEXTO_ACTIVO)
                    .importePagado(BigDecimal.ZERO)
                    .build());
        }
        if (!aGuardar.isEmpty()) {
            procesoGateway.guardarContextosPendientes(aGuardar);
        }
    }

    private void procesarDocumento(BigDecimal personaId, Integer documentoId,
                                   PoliticaArancelariaContexto contexto,
                                   PoliticaArancelariaPersonaResultado resultado) {
        List<PoliticaArancelariaSerie> series = serieGateway
                .findPoliticaByPersonaIdAndDocumentoId(personaId, documentoId);
        if (series.isEmpty()) {
            return;
        }

        Set<Long> chequeraIds = series.stream()
                .map(PoliticaArancelariaSerie::getChequeraId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(HashSet::new));
        Set<Long> conBaja = chequeraIds.isEmpty() ? Set.of()
                : procesoGateway.findChequeraIdsConBaja(new ArrayList<>(chequeraIds));

        Map<Integer, Set<Long>> conBorrador = series.stream()
                .filter(serie -> serie.getFacultadId() != null && serie.getChequeraSerieId() != null)
                .collect(Collectors.groupingBy(PoliticaArancelariaSerie::getFacultadId,
                        Collectors.mapping(PoliticaArancelariaSerie::getChequeraSerieId, Collectors.toSet())))
                .entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey,
                        entry -> procesoGateway.findSeriesConBorradorAbierto(
                                entry.getKey(), entry.getValue())));

        List<PoliticaArancelariaSerie> procesables = new ArrayList<>();
        for (PoliticaArancelariaSerie serie : series) {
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

        Map<GrupoKey, List<PoliticaArancelariaSerie>> grupos = procesables.stream()
                .collect(Collectors.groupingBy(
                        serie -> new GrupoKey(serie.getFacultadId(), serie.getTipoChequeraId(),
                                serie.getAlternativaId()),
                        LinkedHashMap::new, Collectors.toList()));

        for (Map.Entry<GrupoKey, List<PoliticaArancelariaSerie>> entry : grupos.entrySet()) {
            GrupoKey grupo = entry.getKey();
            List<Long> serieIds = entry.getValue().stream()
                    .map(PoliticaArancelariaSerie::getChequeraSerieId)
                    .filter(Objects::nonNull)
                    .toList();
            if (serieIds.isEmpty()) {
                continue;
            }
            List<PoliticaArancelariaCuota> cuotasGrupo = cuotaGateway.findAllPoliticaBySeries(
                    grupo.facultadId(), grupo.tipoChequeraId(), serieIds, grupo.alternativaId());
            Set<String> cuotasConPago = procesoGateway.findCuotaKeysBySeries(
                    grupo.facultadId(), grupo.tipoChequeraId(), serieIds);
            Map<Long, List<PoliticaArancelariaCuota>> cuotasPorSerie = cuotasGrupo.stream()
                    .collect(Collectors.groupingBy(PoliticaArancelariaCuota::getChequeraSerieId));

            for (PoliticaArancelariaSerie serie : entry.getValue()) {
                List<PoliticaArancelariaCuota> cuotas = cuotasPorSerie.getOrDefault(
                        serie.getChequeraSerieId(), List.of());
                List<PoliticaArancelariaCuota> cambiadas = new ArrayList<>();
                for (PoliticaArancelariaCuota cuota : cuotas) {
                    if (!PoliticaArancelariaElegibilidad.esCandidata(cuota, contexto.hoy())) {
                        continue;
                    }
                    PoliticaArancelariaResultado detalle = procesarCuota(serie, cuota,
                            cuotasConPago, documentoId, contexto, cambiadas);
                    resultado.getDetalles().add(detalle);
                    acumular(resultado, detalle);
                }
                if (!cambiadas.isEmpty()) {
                    cuotaGateway.saveAll(cambiadas);
                }
            }
        }
    }

    private PoliticaArancelariaResultado procesarCuota(PoliticaArancelariaSerie serie,
                                                       PoliticaArancelariaCuota candidata,
                                                       Set<String> cuotasConPago, Integer documentoId,
                                                       PoliticaArancelariaContexto contexto,
                                                       List<PoliticaArancelariaCuota> cambiadas) {
        PoliticaArancelariaCuota cuota;
        try {
            cuota = contexto.dryRun()
                    ? cuotaGateway.findById(candidata.getChequeraCuotaId())
                            .orElseThrow(() -> new IllegalStateException("No existe la cuota "
                                    + candidata.getChequeraCuotaId()))
                    : cuotaGateway.findByIdForUpdate(candidata.getChequeraCuotaId())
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
            calculo = calculoService.calcular(cuota, serie, contexto);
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
            String codigo = cuotaGateway.calcularCodigoBarras(cuota);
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

    private PoliticaArancelariaResultado antesDespues(PoliticaArancelariaCuota cuota, Integer documentoId,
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

    private PoliticaArancelariaResultado omitida(PoliticaArancelariaCuota cuota, Integer documentoId,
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

    private void omitirSerie(PoliticaArancelariaPersonaResultado resultado, PoliticaArancelariaSerie serie,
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
        return procesoGateway.findDocumentosPorPersona(personaId);
    }

    private boolean esBaja(PoliticaArancelariaSerie serie, Set<Long> conBaja) {
        if (serie.getChequeraId() != null) {
            return conBaja.contains(serie.getChequeraId());
        }
        return procesoGateway.tieneBaja(serie.getFacultadId(), serie.getTipoChequeraId(),
                serie.getChequeraSerieId());
    }

    private record GrupoKey(Integer facultadId, Integer tipoChequeraId, Integer alternativaId) {
    }
}
