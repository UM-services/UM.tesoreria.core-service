package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.ClickPagosLayout;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.DebitoDirectoLayout;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.DebitoVisaLayout;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.FacturacionBarcodeValidator;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.LayoutFormat;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.PmcLayout;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout.SantanderEfectivoLayout;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CanalGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CuotaDeuda;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.DebitoPendiente;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.FilaPublicacionSantander;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.InconsistenciaGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.LineaGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.PreviewGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.ResultadoGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.ResultadoOperacionDebito;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
                inconsistencias.add(new InconsistenciaGeneracion(null, debito.getDebitoId(),
                        "No existe la cuota del débito"));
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
                inconsistencias.add(new InconsistenciaGeneracion(null, debito.getDebitoId(),
                        "No existe la cuota del débito"));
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
                resultado.add(new InconsistenciaGeneracion(null, null, grupo.size() + " cuotas: " + motivo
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
                inconsistencias.add(new InconsistenciaGeneracion(cuota.getChequeraCuotaId(), null, motivo));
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
        if (cuota.getImporte2() != null && cuota.getImporte1() != null
                && cuota.getImporte2().compareTo(cuota.getImporte1()) < 0) {
            resultado.add(new InconsistenciaGeneracion(cuota.getChequeraCuotaId(), null,
                    "2do importe menor que el 1er importe"));
        }
        if (cuota.getImporte3() != null && cuota.getImporte2() != null
                && cuota.getImporte3().compareTo(cuota.getImporte2()) < 0) {
            resultado.add(new InconsistenciaGeneracion(cuota.getChequeraCuotaId(), null,
                    "3er importe menor que el 2do importe"));
        }
        if (cuota.getVencimiento2() != null && cuota.getVencimiento1() != null
                && cuota.getVencimiento2().isBefore(cuota.getVencimiento1())) {
            resultado.add(new InconsistenciaGeneracion(cuota.getChequeraCuotaId(), null,
                    "2do vencimiento menor que el 1er vencimiento"));
        }
        if (cuota.getVencimiento3() != null && cuota.getVencimiento2() != null
                && cuota.getVencimiento3().isBefore(cuota.getVencimiento2())) {
            resultado.add(new InconsistenciaGeneracion(cuota.getChequeraCuotaId(), null,
                    "3er vencimiento menor que el 2do vencimiento"));
        }
        return resultado;
    }

    private List<InconsistenciaGeneracion> barcodeInconsistencias(CuotaDeuda cuota) {
        return FacturacionBarcodeValidator.inconsistencias(cuota).stream()
                .map(descripcion -> new InconsistenciaGeneracion(cuota.getChequeraCuotaId(), null,
                        descripcion))
                .toList();
    }

    /**
     * Los layouts de facturación (PagoMisCuentas y Click de Pagos) copian el código de barras
     * persistido en la cuota. Si quedó vacío o desfasado respecto de importes/vencimientos, la
     * boleta se emitiría con un código inválido: se bloquea la generación con 422.
     */
    private void validarCodigosBarras(List<CuotaDeuda> cuotas) {
        long afectadas = 0;
        List<String> detalles = new ArrayList<>();
        for (CuotaDeuda cuota : cuotas) {
            List<String> errores = FacturacionBarcodeValidator.inconsistencias(cuota);
            if (errores.isEmpty()) {
                continue;
            }
            afectadas++;
            if (detalles.size() < 5) {
                detalles.add(referencia(cuota) + ": " + errores.get(0));
            }
        }
        if (afectadas == 0) {
            return;
        }
        throw new IllegalStateException("No se puede generar el archivo: " + afectadas
                + " boleta(s) con código de barras inconsistente. Recalcular los códigos de barras "
                + "antes de generar. " + String.join("; ", detalles));
    }

    private String referencia(CuotaDeuda cuota) {
        return cuota.getFacultadId() + "-" + cuota.getTipoChequeraId() + "-" + cuota.getChequeraSerieId()
                + "-" + cuota.getProductoId() + "-" + cuota.getAlternativaId() + "-" + cuota.getCuotaId();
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