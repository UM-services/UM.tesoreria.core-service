package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaInconsistencia;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.exception.CodigosBarrasInconsistentesException;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.ClickPagosLayout;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.DebitoDirectoLayout;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.DebitoVisaLayout;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.FacturacionBarcodeValidator;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.LayoutFormat;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.PmcLayout;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.SantanderEfectivoLayout;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CanalGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CausaInconsistencia;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CuotaDeuda;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CuotaReferencia;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.DebitoPendiente;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.FilaPublicacionSantander;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.InconsistenciaGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.LineaGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.PreviewGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.ResultadoGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.ResultadoOperacionDebito;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.SeveridadInconsistencia;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.SolicitudAnulacion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.SolicitudGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.SolicitudReprogramacion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.CuotaDeudaRepository;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.DebitoGeneracionRepository;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.PagarFileGenerator;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.PayPerTicFileGenerator;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out.SantanderEfectivoFileGenerator;
import um.tesoreria.core.util.CuitTool;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Generación de archivos de facturación y débito.
 *
 * <p>Composición cross-slice autorizada: usa los <em>application services</em> de
 * {@code chequeraCuota}, {@code chequeraSerie} y {@code chequeraPago} para resolver cuotas,
 * personas y pagos. PAGAR y PayPerTIC se delegan a los generadores existentes hasta completar su
 * traslado al slice.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GeneracionArchivoService {

    private static final int DEBITO_TIPO_VISA = 1;
    private static final int DEBITO_TIPO_DIRECTO = 2;
    private static final DateTimeFormatter FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CuotaDeudaRepository cuotaDeudaRepository;
    private final DebitoGeneracionRepository debitoGeneracionRepository;
    private final PagarFileGenerator pagarFileGenerator;
    private final PayPerTicFileGenerator payPerTicFileGenerator;
    private final SantanderEfectivoFileGenerator santanderEfectivoFileGenerator;
    private final ChequeraCuotaService chequeraCuotaService;
    private final ChequeraSerieService chequeraSerieService;
    private final ChequeraPagoService chequeraPagoService;

    public PreviewGeneracion preview(SolicitudGeneracion solicitud) {
        validarPeriodo(solicitud);
        return switch (solicitud.canal()) {
            case PMC -> previewCuotas(solicitud, cuotasPmc(solicitud));
            case CLICK_PAGOS -> previewCuotas(solicitud, cuotaDeudaRepository.findAllMacroByRango(
                    solicitud.desde(), solicitud.hasta()));
            case PAGAR -> previewCuotas(solicitud, cuotaDeudaRepository.findAllByRango(
                    solicitud.desde(), solicitud.hasta()));
            case PAY_PER_TIC -> previewCuotas(solicitud, cuotaDeudaRepository.findPptByRango(
                    solicitud.desde(), solicitud.hasta()));
            case DEBITO_DIRECTO -> previewDebitoDirecto(solicitud);
            case DEBITO_VISA -> previewVisa(solicitud);
            case SANTANDER_EFECTIVO -> previewSantanderEfectivo(solicitud);
        };
    }

    @Transactional
    public ResultadoGeneracion generar(SolicitudGeneracion solicitud) {
        validarPeriodo(solicitud);
        return switch (solicitud.canal()) {
            case PMC -> generarCuotas(solicitud, cuotasPmc(solicitud), true);
            case CLICK_PAGOS -> generarCuotas(solicitud, cuotaDeudaRepository.findAllMacroByRango(
                    solicitud.desde(), solicitud.hasta()), false);
            case DEBITO_DIRECTO -> generarDebitoDirecto(solicitud);
            case DEBITO_VISA -> generarVisa(solicitud);
            case PAGAR -> completarConteos(pagarFileGenerator.generar(solicitud.desde(), solicitud.hasta()),
                    preview(solicitud));
            case PAY_PER_TIC -> completarConteos(payPerTicFileGenerator.generar(solicitud.desde(), solicitud.hasta()),
                    preview(solicitud));
            case SANTANDER_EFECTIVO -> generarSantanderEfectivo(solicitud);
        };
    }

    @Transactional
    public ResultadoOperacionDebito anular(SolicitudAnulacion solicitud) {
        if (solicitud.canal() == null || !solicitud.canal().isDebito()) {
            throw new IllegalArgumentException("La anulación de envío sólo aplica a canales de débito");
        }
        if (solicitud.fechaEnvio() == null) {
            throw new IllegalArgumentException("La fecha de envío es obligatoria");
        }
        Integer debitoTipoId = solicitud.canal() == CanalGeneracion.DEBITO_VISA
                ? DEBITO_TIPO_VISA : DEBITO_TIPO_DIRECTO;
        boolean soloSantander = solicitud.canal() == CanalGeneracion.DEBITO_DIRECTO
                && solicitud.soloSantander();
        boolean soloOtrosBancos = solicitud.canal() == CanalGeneracion.DEBITO_DIRECTO
                && solicitud.soloOtrosBancos();

        int anulados = 0;
        int omitidos = 0;
        for (DebitoPendiente debito : debitoGeneracionRepository.findByFechaEnvio(
                solicitud.fechaEnvio(), soloSantander, soloOtrosBancos, debitoTipoId)) {
            if (tienePago(debito)) {
                omitidos++;
                continue;
            }
            debitoGeneracionRepository.marcarFechaEnvio(debito.getDebitoId(), null);
            anulados++;
        }
        return new ResultadoOperacionDebito("ANULACION", anulados, omitidos);
    }

    @Transactional
    public ResultadoOperacionDebito reprogramar(SolicitudReprogramacion solicitud) {
        if (solicitud.desde() == null || solicitud.hasta() == null) {
            throw new IllegalArgumentException("El período desde/hasta es obligatorio");
        }
        if (solicitud.fechaVencimiento() == null) {
            throw new IllegalArgumentException("La fecha de vencimiento es obligatoria");
        }
        int actualizados = 0;
        int omitidos = 0;
        for (DebitoPendiente debito : debitoGeneracionRepository.findPendientes(
                solicitud.desde(), solicitud.hasta(), solicitud.soloSantander(),
                solicitud.soloOtrosBancos(), DEBITO_TIPO_DIRECTO)) {
            ChequeraCuota cuota = buscarCuota(debito);
            if (cuota == null || tienePago(debito) || cuota.getVencimiento1() == null
                    || cuota.getVencimiento1().isAfter(solicitud.fechaVencimiento())) {
                omitidos++;
                continue;
            }
            OffsetDateTime nuevaFecha = solicitud.fechaVencimiento();
            cuota.setVencimiento1(nuevaFecha);
            if (cuota.getVencimiento2() == null || cuota.getVencimiento2().isBefore(nuevaFecha.plusDays(1))) {
                cuota.setVencimiento2(nuevaFecha.plusDays(1));
            }
            if (cuota.getVencimiento3() == null
                    || cuota.getVencimiento3().isBefore(cuota.getVencimiento2().plusDays(1))) {
                cuota.setVencimiento3(cuota.getVencimiento2().plusDays(1));
            }
            chequeraCuotaService.update(cuota, cuota.getChequeraCuotaId());
            debitoGeneracionRepository.findAllAsociados(debito.getFacultadId(), debito.getTipoChequeraId(),
                            debito.getChequeraSerieId(), debito.getProductoId(), debito.getAlternativaId(),
                            debito.getCuotaId())
                    .forEach(asociado -> debitoGeneracionRepository.actualizarFechaVencimiento(
                            asociado.getDebitoId(), nuevaFecha));
            actualizados++;
        }
        return new ResultadoOperacionDebito("REPROGRAMACION", actualizados, omitidos);
    }

    private List<CuotaDeuda> cuotasPmc(SolicitudGeneracion solicitud) {
        if (solicitud.grupo() != null) {
            return cuotaDeudaRepository.findAllByGrupoRango(solicitud.grupo(),
                    solicitud.desde(), solicitud.hasta());
        }
        return cuotaDeudaRepository.findAllByRango(solicitud.desde(), solicitud.hasta());
    }

    private PreviewGeneracion previewCuotas(SolicitudGeneracion solicitud, List<CuotaDeuda> cuotas) {
        List<LineaGeneracion> lineas = cuotas.stream().map(this::linea).toList();
        List<InconsistenciaGeneracion> inconsistencias = new ArrayList<>();
        cuotas.forEach(cuota -> {
            inconsistencias.addAll(inconsistencias(cuota));
            inconsistencias.addAll(barcodeInconsistencias(cuota));
        });
        return new PreviewGeneracion(solicitud.canal(), lineas.size(), total(cuotas), 0,
                inconsistencias, lineas);
    }

    private PreviewGeneracion previewDebitoDirecto(SolicitudGeneracion solicitud) {
        List<LineaGeneracion> lineas = new ArrayList<>();
        List<InconsistenciaGeneracion> inconsistencias = new ArrayList<>();
        int excluidos = 0;
        for (DebitoPendiente debito : debitoGeneracionRepository.findPendientes(
                solicitud.desde(), solicitud.hasta(), solicitud.soloSantander(),
                solicitud.soloOtrosBancos(), DEBITO_TIPO_DIRECTO)) {
            ChequeraCuota cuota = buscarCuota(debito);
            if (cuota == null) {
                inconsistencias.add(InconsistenciaGeneracion.datosDebito(debito.getDebitoId(),
                        "No existe la cuota del débito", referencia(debito, null)));
                excluidos++;
                continue;
            }
            if (cuota.getBaja() != null && cuota.getBaja() != 0) {
                excluidos++;
                continue;
            }
            if (cuota.getImporte1() == null || cuota.getImporte1().compareTo(BigDecimal.ZERO) <= 0
                    || tienePago(debito)) {
                excluidos++;
                continue;
            }
            lineas.add(linea(debito, cuota));
        }
        return new PreviewGeneracion(solicitud.canal(), lineas.size(), totalLineas(lineas),
                excluidos, inconsistencias, lineas);
    }

    private PreviewGeneracion previewVisa(SolicitudGeneracion solicitud) {
        List<LineaGeneracion> lineas = new ArrayList<>();
        List<InconsistenciaGeneracion> inconsistencias = new ArrayList<>();
        int excluidos = 0;
        for (DebitoPendiente debito : debitoGeneracionRepository.findNoEnviadosAltas(
                solicitud.desde(), solicitud.hasta(), DEBITO_TIPO_VISA)) {
            ChequeraCuota cuota = buscarCuota(debito);
            if (cuota == null) {
                inconsistencias.add(InconsistenciaGeneracion.datosDebito(debito.getDebitoId(),
                        "No existe la cuota del débito", referencia(debito, null)));
                excluidos++;
                continue;
            }
            if (cuota.getBaja() != null && cuota.getBaja() != 0) {
                excluidos++;
                continue;
            }
            lineas.add(linea(debito, cuota));
        }
        return new PreviewGeneracion(solicitud.canal(), lineas.size(), totalLineas(lineas),
                excluidos, inconsistencias, lineas);
    }

    private ResultadoGeneracion generarCuotas(SolicitudGeneracion solicitud, List<CuotaDeuda> cuotas,
                                              boolean pmc) {
        validarCodigosBarras(cuotas);
        List<String> lineas = new ArrayList<>();
        OffsetDateTime hoy = hoy();
        BigDecimal total = total(cuotas);
        lineas.add(pmc ? PmcLayout.header(hoy) : ClickPagosLayout.header(hoy));
        cuotas.forEach(cuota -> lineas.add(pmc ? PmcLayout.detalle(cuota) : ClickPagosLayout.detalle(cuota)));
        lineas.add(pmc ? PmcLayout.trailer(hoy, cuotas.size(), total)
                : ClickPagosLayout.trailer(hoy, cuotas.size(), total));
        String filename = (pmc ? "PMC_" : "ClickDePagos_") + hoy.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + ".txt";
        return new ResultadoGeneracion(filename, "text/plain", bytes(lineas), cuotas.size(), total);
    }

    private PreviewGeneracion previewSantanderEfectivo(SolicitudGeneracion solicitud) {
        SeleccionSantander seleccion = seleccionarSantanderEfectivo(solicitud);
        List<LineaGeneracion> lineas = seleccion.cuotas().stream().map(this::linea).toList();
        return new PreviewGeneracion(solicitud.canal(), lineas.size(), total(seleccion.cuotas()),
                seleccion.excluidos(), resumirPorMotivo(seleccion.inconsistencias()), lineas);
    }

    /** Cantidad máxima de cuotas que se detallan por motivo en la vista previa. */
    static final int MAX_DETALLE_POR_MOTIVO = 20;

    /**
     * Agrupa las exclusiones por motivo. Cuando un motivo reúne más de {@link #MAX_DETALLE_POR_MOTIVO}
     * cuotas, informa primero el total ("1200 cuotas: La cuota está pagada") y detalla sólo las primeras.
     * Los motivos con pocas cuotas se informan completos, como vienen.
     */
    private List<InconsistenciaGeneracion> resumirPorMotivo(List<InconsistenciaGeneracion> inconsistencias) {
        java.util.Map<String, List<InconsistenciaGeneracion>> porMotivo = new java.util.LinkedHashMap<>();
        for (InconsistenciaGeneracion inconsistencia : inconsistencias) {
            String descripcion = inconsistencia.descripcion() == null ? "" : inconsistencia.descripcion();
            int dosPuntos = descripcion.indexOf(':');
            String motivo = dosPuntos < 0 ? descripcion : descripcion.substring(0, dosPuntos);
            porMotivo.computeIfAbsent(motivo, k -> new ArrayList<>()).add(inconsistencia);
        }
        List<InconsistenciaGeneracion> resultado = new ArrayList<>();
        porMotivo.forEach((motivo, grupo) -> {
            if (grupo.size() > MAX_DETALLE_POR_MOTIVO) {
                resultado.add(InconsistenciaGeneracion.resumen(grupo.size() + " cuotas: " + motivo
                        + " (se detallan las primeras " + MAX_DETALLE_POR_MOTIVO + ")"));
            }
            resultado.addAll(grupo.subList(0, Math.min(grupo.size(), MAX_DETALLE_POR_MOTIVO)));
        });
        return resultado;
    }

    private ResultadoGeneracion generarSantanderEfectivo(SolicitudGeneracion solicitud) {
        SeleccionSantander seleccion = seleccionarSantanderEfectivo(solicitud);
        byte[] planilla = santanderEfectivoFileGenerator.generar(seleccion.filas(), solicitud.tipoPublicacionConDefault());
        return new ResultadoGeneracion(SantanderEfectivoLayout.filename(hoy()),
                SantanderEfectivoLayout.CONTENT_TYPE_XLSX, planilla, seleccion.filas().size(),
                total(seleccion.cuotas()));
    }

    /**
     * Cuotas que se publican en Santander efectivo (las mismas que PMC) y las que se excluyen con su
     * motivo: pagadas, dadas de baja, sin importe o sin primer vencimiento. No se descartan los períodos
     * pasados. Santander exige además que la persona tenga un CUIT/CUIL de 11 dígitos y un número de cliente de hasta 15. Los datos de
     * la persona vienen con la cuota (sin consultar cada chequera), para no frenar la vista previa.
     * Con el DNI o legajo de una persona (número y tipo de documento) sólo se toman sus cuotas.
     */
    private SeleccionSantander seleccionarSantanderEfectivo(SolicitudGeneracion solicitud) {
        validarFiltroPersona(solicitud);
        List<CuotaDeuda> cuotas = new ArrayList<>();
        List<FilaPublicacionSantander> filas = new ArrayList<>();
        List<InconsistenciaGeneracion> inconsistencias = new ArrayList<>();
        int excluidos = 0;
        for (CuotaDeuda cuota : cuotasPmc(solicitud)) {
            if (!coincideConLaPersona(cuota, solicitud)) {
                continue;
            }
            String motivo = SantanderEfectivoLayout.motivoExclusion(cuota);
            String numeroCliente = null;
            String cuit = null;
            if (motivo == null && cuota.getPersonaId() == null) {
                motivo = "No se encontró la persona de la chequera";
            }
            if (motivo == null) {
                numeroCliente = cuota.getPersonaId().toBigInteger().toString();
                cuit = CuitTool.paraArchivo(cuota.getPersonaCuit(), cuota.getPersonaId().toPlainString(),
                        cuota.getPersonaSexo());
                if (numeroCliente.length() > 15) {
                    motivo = "El número de cliente supera los 15 caracteres";
                } else if (cuit.length() != 11) {
                    motivo = "CUIT/CUIL inválido: " + cuit;
                }
            }
            if (motivo != null) {
                inconsistencias.add(InconsistenciaGeneracion.exclusion(
                        cuota.getChequeraCuotaId(), motivo, referencia(cuota)));
                excluidos++;
                continue;
            }
            cuotas.add(cuota);
            filas.add(SantanderEfectivoLayout.fila(cuota, cuit, numeroCliente));
        }
        return new SeleccionSantander(cuotas, filas, inconsistencias, excluidos);
    }

    private void validarFiltroPersona(SolicitudGeneracion solicitud) {
        if ((solicitud.personaId() == null) != (solicitud.documentoId() == null)) {
            throw new IllegalArgumentException(
                    "Para elegir una persona hay que indicar el número (DNI o legajo) y el tipo de documento");
        }
    }

    private boolean coincideConLaPersona(CuotaDeuda cuota, SolicitudGeneracion solicitud) {
        if (solicitud.personaId() == null) {
            return true;
        }
        return cuota.getPersonaId() != null
                && cuota.getPersonaId().compareTo(solicitud.personaId()) == 0
                && solicitud.documentoId().equals(cuota.getDocumentoId());
    }

    private record SeleccionSantander(List<CuotaDeuda> cuotas, List<FilaPublicacionSantander> filas,
                                      List<InconsistenciaGeneracion> inconsistencias, int excluidos) {
    }

    private ResultadoGeneracion generarDebitoDirecto(SolicitudGeneracion solicitud) {
        OffsetDateTime hoy = hoy();
        String hora = LayoutFormat.hora(OffsetDateTime.now(ZoneOffset.UTC), "HHmmss");
        List<String> lineas = new ArrayList<>();
        int registros = 0;
        long totalCentavos = 0;
        for (DebitoPendiente debito : debitoGeneracionRepository.findPendientes(
                solicitud.desde(), solicitud.hasta(), solicitud.soloSantander(),
                solicitud.soloOtrosBancos(), DEBITO_TIPO_DIRECTO)) {
            ChequeraCuota cuota = buscarCuota(debito);
            if (cuota == null || (cuota.getBaja() != null && cuota.getBaja() != 0)
                    || cuota.getImporte1() == null || cuota.getImporte1().compareTo(BigDecimal.ZERO) <= 0
                    || tienePago(debito)) {
                continue;
            }
            String cbu = DebitoDirectoLayout.normalizarCbu(debito.getCbu());
            if (!Objects.equals(cbu, debito.getCbu())) {
                debitoGeneracionRepository.actualizarCbu(debito.getDebitoId(), cbu);
                debito.setCbu(cbu);
            }
            ChequeraSerie serie = buscarSerie(debito);
            String documentoId = serie == null || serie.getDocumentoId() == null
                    ? "" : String.valueOf(serie.getDocumentoId());
            String personaId = serie == null || serie.getPersonaId() == null
                    ? "" : serie.getPersonaId().toBigInteger().toString();
            lineas.add(DebitoDirectoLayout.detalle(debito, cuota.getImporte1(), documentoId, personaId, hoy, hora));
            registros++;
            totalCentavos += LayoutFormat.centavos(cuota.getImporte1());
            debitoGeneracionRepository.marcarFechaEnvio(debito.getDebitoId(), hoy);
        }
        lineas.add(DebitoDirectoLayout.control(hoy, hora, registros, totalCentavos));
        String filename = DebitoDirectoLayout.filename(solicitud.soloSantander(),
                solicitud.soloOtrosBancos(), hoy);
        return new ResultadoGeneracion(filename, "text/plain", bytes(lineas), registros,
                BigDecimal.valueOf(totalCentavos).movePointLeft(2));
    }

    private ResultadoGeneracion generarVisa(SolicitudGeneracion solicitud) {
        OffsetDateTime hoy = hoy();
        String hora = LayoutFormat.hora(OffsetDateTime.now(ZoneOffset.UTC), "HHmmss");
        List<String> lineas = new ArrayList<>();
        int registros = 0;
        long totalImporte = 0;
        lineas.add(DebitoVisaLayout.header(hoy, hora));
        for (DebitoPendiente debito : debitoGeneracionRepository.findNoEnviadosAltas(
                solicitud.desde(), solicitud.hasta(), DEBITO_TIPO_VISA)) {
            ChequeraCuota cuota = buscarCuota(debito);
            if (cuota == null || (cuota.getBaja() != null && cuota.getBaja() != 0)) {
                continue;
            }
            ChequeraSerie serie = buscarSerie(debito);
            Integer claseChequeraId = serie == null || serie.getTipoChequera() == null
                    ? null : serie.getTipoChequera().getClaseChequeraId();
            boolean primerEnvio = !debitoGeneracionRepository.existsEnviadoByCuota(
                    debito.getFacultadId(), debito.getTipoChequeraId(), debito.getChequeraSerieId(),
                    debito.getProductoId(), debito.getAlternativaId(), debito.getCuotaId(), DEBITO_TIPO_VISA);
            lineas.add(DebitoVisaLayout.detalle(debito, cuota.getImporte1(), claseChequeraId,
                    solicitud.descuentoConDefault(), primerEnvio));
            registros++;
            totalImporte += DebitoVisaLayout.importeConDescuento(cuota.getImporte1(), claseChequeraId,
                    solicitud.descuentoConDefault());
            debitoGeneracionRepository.marcarFechaEnvio(debito.getDebitoId(), hoy);
        }
        lineas.add(DebitoVisaLayout.trailer(hoy, hora, registros, totalImporte));
        return new ResultadoGeneracion("DEBLIQC.txt", "text/plain", bytes(lineas), registros,
                BigDecimal.valueOf(totalImporte));
    }

    private ChequeraCuota buscarCuota(DebitoPendiente debito) {
        try {
            return chequeraCuotaService.findByUnique(debito.getFacultadId(), debito.getTipoChequeraId(),
                    debito.getChequeraSerieId(), debito.getProductoId(), debito.getAlternativaId(),
                    debito.getCuotaId());
        } catch (RuntimeException e) {
            return null;
        }
    }

    private ChequeraSerie buscarSerie(DebitoPendiente debito) {
        try {
            return chequeraSerieService.findByUnique(debito.getFacultadId(), debito.getTipoChequeraId(),
                    debito.getChequeraSerieId());
        } catch (ChequeraSerieException e) {
            return null;
        }
    }

    private boolean tienePago(DebitoPendiente debito) {
        return chequeraPagoService.isPagado(debito.getFacultadId(), debito.getTipoChequeraId(),
                debito.getChequeraSerieId(), debito.getProductoId(), debito.getAlternativaId(),
                debito.getCuotaId());
    }

    private LineaGeneracion linea(CuotaDeuda cuota) {
        return new LineaGeneracion(cuota.getFacultadId(), cuota.getTipoChequeraId(),
                cuota.getChequeraSerieId(), cuota.getProductoId(), cuota.getAlternativaId(),
                cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(), cuota.getImporte1(),
                cuota.getVencimiento1(), cuota.getVencimiento2(), cuota.getVencimiento3(),
                cuota.getFacultadNombre(), cuota.getTipoChequeraNombre(), cuota.getGeograficaNombre(),
                cuota.getPersonaNombre(), cuota.getProductoNombre(), cuota.getLectivoNombre(),
                null, null, null, null);
    }

    private LineaGeneracion linea(DebitoPendiente debito, ChequeraCuota cuota) {
        ChequeraSerie serie = buscarSerie(debito);
        return new LineaGeneracion(debito.getFacultadId(), debito.getTipoChequeraId(),
                debito.getChequeraSerieId(), debito.getProductoId(), debito.getAlternativaId(),
                debito.getCuotaId(), cuota.getMes(), cuota.getAnho(), cuota.getImporte1(),
                cuota.getVencimiento1(), cuota.getVencimiento2(), cuota.getVencimiento3(),
                serie == null || serie.getFacultad() == null ? null : serie.getFacultad().getNombre(),
                serie == null || serie.getTipoChequera() == null ? null : serie.getTipoChequera().getNombre(),
                serie == null || serie.getGeografica() == null ? null : serie.getGeografica().getNombre(),
                nombrePersona(serie),
                cuota.getProducto() == null ? null : cuota.getProducto().getNombre(),
                serie == null || serie.getLectivo() == null ? null : serie.getLectivo().getNombre(),
                debito.getDebitoId(), debito.getCbu(), debito.getNumeroTarjeta(),
                debito.getFechaVencimiento());
    }

    private String nombrePersona(ChequeraSerie serie) {
        if (serie == null || serie.getPersona() == null) {
            return null;
        }
        return (Objects.toString(serie.getPersona().getApellido(), "") + ", "
                + Objects.toString(serie.getPersona().getNombre(), "")).trim();
    }

    private List<InconsistenciaGeneracion> inconsistencias(CuotaDeuda cuota) {
        List<InconsistenciaGeneracion> resultado = new ArrayList<>();
        CuotaReferencia referencia = referencia(cuota);
        if (cuota.getImporte2() != null && cuota.getImporte1() != null
                && cuota.getImporte2().compareTo(cuota.getImporte1()) < 0) {
            resultado.add(InconsistenciaGeneracion.datos(cuota.getChequeraCuotaId(),
                    "2do importe menor que el 1er importe", referencia));
        }
        if (cuota.getImporte3() != null && cuota.getImporte2() != null
                && cuota.getImporte3().compareTo(cuota.getImporte2()) < 0) {
            resultado.add(InconsistenciaGeneracion.datos(cuota.getChequeraCuotaId(),
                    "3er importe menor que el 2do importe", referencia));
        }
        if (cuota.getVencimiento2() != null && cuota.getVencimiento1() != null
                && cuota.getVencimiento2().isBefore(cuota.getVencimiento1())) {
            resultado.add(InconsistenciaGeneracion.datos(cuota.getChequeraCuotaId(),
                    "2do vencimiento menor que el 1er vencimiento", referencia));
        }
        if (cuota.getVencimiento3() != null && cuota.getVencimiento2() != null
                && cuota.getVencimiento3().isBefore(cuota.getVencimiento2())) {
            resultado.add(InconsistenciaGeneracion.datos(cuota.getChequeraCuotaId(),
                    "3er vencimiento menor que el 2do vencimiento", referencia));
        }
        return resultado;
    }

    private List<InconsistenciaGeneracion> barcodeInconsistencias(CuotaDeuda cuota) {
        CuotaReferencia referencia = referencia(cuota);
        return FacturacionBarcodeValidator.inconsistencias(cuota).stream()
                .map(descripcion -> InconsistenciaGeneracion.barcode(
                        cuota.getChequeraCuotaId(), descripcion, referencia))
                .toList();
    }

    /**
     * Inconsistencias de todo un período bajo el mismo modelo enriquecido de la previsualización:
     * código de barras e importes/vencimientos de la vista de deuda, más las reglas del legacy
     * (incluida la de importe original) sobre las cuotas. Sirve para la pantalla transversal de
     * inconsistencias sin tener que previsualizar un canal.
     */
    public List<InconsistenciaGeneracion> inconsistenciasPeriodo(OffsetDateTime desde, OffsetDateTime hasta) {
        Map<Long, List<Deteccion>> detecciones = new LinkedHashMap<>();
        for (ChequeraCuotaInconsistencia cuota : chequeraCuotaService.findAllInconsistenciasResumen(desde, hasta)) {
            List<Deteccion> encontradas = detectar(cuota);
            if (!encontradas.isEmpty()) {
                detecciones.put(cuota.chequeraCuotaId(), encontradas);
            }
        }
        if (detecciones.isEmpty()) {
            return List.of();
        }
        Map<Long, ChequeraCuota> completas = chequeraCuotaService
                .findAllById(new ArrayList<>(detecciones.keySet()))
                .stream()
                .collect(Collectors.toMap(ChequeraCuota::getChequeraCuotaId, cuota -> cuota));
        List<InconsistenciaGeneracion> resultado = new ArrayList<>();
        detecciones.forEach((chequeraCuotaId, encontradas) -> {
            ChequeraCuota completa = completas.get(chequeraCuotaId);
            CuotaReferencia referencia = completa == null ? null : referencia(completa);
            for (Deteccion deteccion : encontradas) {
                resultado.add(new InconsistenciaGeneracion(chequeraCuotaId, null,
                        deteccion.descripcion(), deteccion.severidad(), deteccion.causa(), referencia));
            }
        });
        return resultado;
    }

    private List<Deteccion> detectar(ChequeraCuotaInconsistencia cuota) {
        List<Deteccion> resultado = new ArrayList<>();
        for (String descripcion : FacturacionBarcodeValidator.inconsistencias(aCuotaDeuda(cuota))) {
            resultado.add(new Deteccion(descripcion, SeveridadInconsistencia.BLOQUEANTE,
                    CausaInconsistencia.CODIGO_BARRAS));
        }
        if (cuota.vencimiento1() != null && cuota.vencimiento2() != null
                && cuota.vencimiento1().isAfter(cuota.vencimiento2())) {
            resultado.add(Deteccion.advertencia("2do vencimiento menor que el 1er vencimiento"));
        }
        if (cuota.vencimiento2() != null && cuota.vencimiento3() != null
                && cuota.vencimiento2().isAfter(cuota.vencimiento3())) {
            resultado.add(Deteccion.advertencia("3er vencimiento menor que el 2do vencimiento"));
        }
        if (cuota.importe1() != null && cuota.importe2() != null
                && cuota.importe1().compareTo(cuota.importe2()) > 0) {
            resultado.add(Deteccion.advertencia("2do importe menor que el 1er importe"));
        }
        if (cuota.importe2() != null && cuota.importe3() != null
                && cuota.importe2().compareTo(cuota.importe3()) > 0) {
            resultado.add(Deteccion.advertencia("3er importe menor que el 2do importe"));
        }
        agregarSiExcedeOriginal(resultado, "1er", cuota.importe1Original(), cuota.importe1());
        agregarSiExcedeOriginal(resultado, "2do", cuota.importe2Original(), cuota.importe2());
        agregarSiExcedeOriginal(resultado, "3er", cuota.importe3Original(), cuota.importe3());
        return resultado;
    }

    private void agregarSiExcedeOriginal(List<Deteccion> resultado, String orden,
                                         BigDecimal original, BigDecimal importe) {
        if (original != null && importe != null
                && original.multiply(BigDecimal.valueOf(49)).compareTo(importe) < 0) {
            resultado.add(Deteccion.advertencia(orden + " importe mayor a 49 veces el original"));
        }
    }

    private CuotaDeuda aCuotaDeuda(ChequeraCuotaInconsistencia cuota) {
        return CuotaDeuda.builder()
                .chequeraCuotaId(cuota.chequeraCuotaId())
                .chequeraId(cuota.chequeraId())
                .facultadId(cuota.facultadId())
                .tipoChequeraId(cuota.tipoChequeraId())
                .chequeraSerieId(cuota.chequeraSerieId())
                .productoId(cuota.productoId())
                .alternativaId(cuota.alternativaId())
                .cuotaId(cuota.cuotaId())
                .mes(cuota.mes())
                .anho(cuota.anho())
                .vencimiento1(cuota.vencimiento1())
                .vencimiento2(cuota.vencimiento2())
                .vencimiento3(cuota.vencimiento3())
                .importe1(cuota.importe1())
                .importe2(cuota.importe2())
                .importe3(cuota.importe3())
                .codigoBarras(cuota.codigoBarras())
                .build();
    }

    private record Deteccion(String descripcion, SeveridadInconsistencia severidad,
                             CausaInconsistencia causa) {

        static Deteccion advertencia(String descripcion) {
            return new Deteccion(descripcion, SeveridadInconsistencia.ADVERTENCIA,
                    CausaInconsistencia.DATOS_CUOTA);
        }
    }

    /**
     * Los layouts de facturación (PagoMisCuentas y Click de Pagos) copian el código de barras
     * persistido en la cuota. Si quedó vacío o desfasado respecto de importes/vencimientos, la
     * boleta se emitiría con un código inválido: se bloquea la generación con 422.
     */
    private void validarCodigosBarras(List<CuotaDeuda> cuotas) {
        List<InconsistenciaGeneracion> bloqueantes = new ArrayList<>();
        for (CuotaDeuda cuota : cuotas) {
            CuotaReferencia referencia = referencia(cuota);
            for (String error : FacturacionBarcodeValidator.inconsistencias(cuota)) {
                bloqueantes.add(InconsistenciaGeneracion.barcode(
                        cuota.getChequeraCuotaId(), error, referencia));
            }
        }
        if (bloqueantes.isEmpty()) {
            return;
        }
        long afectadas = bloqueantes.stream()
                .map(InconsistenciaGeneracion::chequeraCuotaId)
                .filter(Objects::nonNull)
                .distinct()
                .count();
        String detalles = bloqueantes.stream().limit(5)
                .map(this::describirInconsistencia)
                .collect(Collectors.joining("; "));
        throw new CodigosBarrasInconsistentesException("No se puede generar el archivo: " + afectadas
                + " boleta(s) con código de barras inconsistente. Recalcular los códigos de barras "
                + "antes de generar. " + detalles, bloqueantes);
    }

    private String describirInconsistencia(InconsistenciaGeneracion inconsistencia) {
        return describirReferencia(inconsistencia.referencia()) + ": " + inconsistencia.descripcion();
    }

    private String describirReferencia(CuotaReferencia referencia) {
        if (referencia == null) {
            return "cuota sin datos";
        }
        StringBuilder descripcion = new StringBuilder();
        if (referencia.personaNombre() != null && !referencia.personaNombre().isBlank()) {
            descripcion.append(referencia.personaNombre());
        }
        if (referencia.personaId() != null) {
            if (descripcion.length() > 0) {
                descripcion.append(' ');
            }
            descripcion.append("(doc. ")
                    .append(referencia.personaId().stripTrailingZeros().toPlainString()).append(')');
        }
        if (descripcion.length() > 0) {
            descripcion.append(" — ");
        }
        descripcion.append(Objects.toString(referencia.facultadNombre(),
                "Facultad " + Objects.toString(referencia.facultadId(), "?")));
        descripcion.append(" / ").append(Objects.toString(referencia.tipoChequeraNombre(),
                "Tipo " + Objects.toString(referencia.tipoChequeraId(), "?")));
        descripcion.append(" / Chequera ").append(Objects.toString(referencia.chequeraSerieId(), "?"));
        descripcion.append(" / ").append(Objects.toString(referencia.productoNombre(),
                "Producto " + Objects.toString(referencia.productoId(), "?")));
        descripcion.append(" / Cuota ").append(Objects.toString(referencia.cuotaId(), "?"));
        if (referencia.mes() != null && referencia.anho() != null) {
            descripcion.append(" (").append(String.format("%02d/%d", referencia.mes(), referencia.anho())).append(')');
        }
        if (referencia.vencimiento1() != null) {
            descripcion.append(", vence ")
                    .append(referencia.vencimiento1().toLocalDate().format(FECHA_CORTA));
        }
        return descripcion.toString();
    }

    private CuotaReferencia referencia(CuotaDeuda cuota) {
        return new CuotaReferencia(cuota.getChequeraId(), cuota.getFacultadId(), cuota.getFacultadNombre(),
                cuota.getTipoChequeraId(), cuota.getTipoChequeraNombre(), cuota.getChequeraSerieId(),
                cuota.getGeograficaNombre(), cuota.getLectivoNombre(), cuota.getPersonaId(),
                cuota.getDocumentoId(), cuota.getPersonaNombre(), cuota.getProductoId(),
                cuota.getProductoNombre(), cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(),
                cuota.getAnho(), cuota.getVencimiento1(), cuota.getImporte1(), cuota.getCodigoBarras());
    }

    private CuotaReferencia referencia(ChequeraCuota cuota) {
        var serie = cuota.getChequeraSerie();
        return new CuotaReferencia(cuota.getChequeraId(), cuota.getFacultadId(),
                cuota.getFacultad() == null ? null : cuota.getFacultad().getNombre(),
                cuota.getTipoChequeraId(),
                cuota.getTipoChequera() == null ? null : cuota.getTipoChequera().getNombre(),
                cuota.getChequeraSerieId(),
                serie == null || serie.getGeografica() == null ? null : serie.getGeografica().getNombre(),
                serie == null || serie.getLectivo() == null ? null : serie.getLectivo().getNombre(),
                serie == null ? null : serie.getPersonaId(),
                serie == null ? null : serie.getDocumentoId(),
                serie == null || serie.getPersona() == null ? null
                        : (Objects.toString(serie.getPersona().getApellido(), "") + ", "
                        + Objects.toString(serie.getPersona().getNombre(), "")).trim(),
                cuota.getProductoId(),
                cuota.getProducto() == null ? null : cuota.getProducto().getNombre(),
                cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                cuota.getVencimiento1(), cuota.getImporte1(), cuota.getCodigoBarras());
    }

    private CuotaReferencia referencia(DebitoPendiente debito, ChequeraCuota cuota) {
        ChequeraSerie serie = buscarSerie(debito);
        return new CuotaReferencia(serie == null ? null : serie.getChequeraId(),
                debito.getFacultadId(),
                serie == null || serie.getFacultad() == null ? null : serie.getFacultad().getNombre(),
                debito.getTipoChequeraId(),
                serie == null || serie.getTipoChequera() == null ? null : serie.getTipoChequera().getNombre(),
                debito.getChequeraSerieId(),
                serie == null || serie.getGeografica() == null ? null : serie.getGeografica().getNombre(),
                serie == null || serie.getLectivo() == null ? null : serie.getLectivo().getNombre(),
                serie == null ? null : serie.getPersonaId(),
                serie == null ? null : serie.getDocumentoId(),
                nombrePersona(serie),
                debito.getProductoId(),
                cuota == null || cuota.getProducto() == null ? null : cuota.getProducto().getNombre(),
                debito.getAlternativaId(), debito.getCuotaId(),
                cuota == null ? null : cuota.getMes(), cuota == null ? null : cuota.getAnho(),
                cuota == null ? null : cuota.getVencimiento1(),
                cuota == null ? null : cuota.getImporte1(),
                cuota == null ? null : cuota.getCodigoBarras());
    }

    private BigDecimal total(List<CuotaDeuda> cuotas) {
        return cuotas.stream().map(CuotaDeuda::getImporte1)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal totalLineas(List<LineaGeneracion> lineas) {
        return lineas.stream().map(LineaGeneracion::importe)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private ResultadoGeneracion completarConteos(ResultadoGeneracion resultado, PreviewGeneracion preview) {
        return new ResultadoGeneracion(resultado.filename(), resultado.contentType(), resultado.bytes(),
                preview.registros(), preview.total());
    }

    private byte[] bytes(List<String> lineas) {
        return (String.join("\r\n", lineas) + "\r\n").getBytes(StandardCharsets.ISO_8859_1);
    }

    private OffsetDateTime hoy() {
        return LocalDate.now(ZoneOffset.UTC).atStartOfDay().atOffset(ZoneOffset.UTC);
    }

    private void validarPeriodo(SolicitudGeneracion solicitud) {
        if (solicitud == null || solicitud.canal() == null) {
            throw new IllegalArgumentException("Canal de generación requerido");
        }
        if (solicitud.desde() == null || solicitud.hasta() == null) {
            throw new IllegalArgumentException("El período desde/hasta es obligatorio");
        }
        if (solicitud.desde().isAfter(solicitud.hasta())) {
            throw new IllegalArgumentException("El período es inválido: desde es posterior a hasta");
        }
    }

}