package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception.ChequeraCuotaException;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.application.exception.LectivoCuotaException;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.application.service.LectivoCuotaService;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.model.LectivoCuota;
import um.tesoreria.core.util.CodigoI2of5;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.RecalculateCuotaByUniqueIndexUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.SanitizeChequeraCuotaArancelUseCase;
import um.tesoreria.core.hexagonal.lectivo.application.service.LectivoService;
import um.tesoreria.core.util.Tool;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class RecalculateCuotaByUniqueIndexUseCaseImpl implements RecalculateCuotaByUniqueIndexUseCase {

    private final ChequeraCuotaService chequeraCuotaService;
    private final LectivoCuotaService lectivoCuotaService;
    private final LectivoService lectivoService;
    private final ChequeraSerieService chequeraSerieService;
    private final SanitizeChequeraCuotaArancelUseCase sanitizeChequeraCuotaArancelUseCase;
    private final UpdateBarrasUseCase updateBarrasUseCase;

    @Override
    public ChequeraCuota recalculateCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId, Integer plazo) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.recalculateCuota\n\n");
        var ahora = OffsetDateTime.now();
        var cuotaEnRevision = findCuotaEnRevision(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId, ahora);
        if (cuotaEnRevision.getVencimiento3().isAfter(ahora)) {
            return cuotaEnRevision;
        }
        log.debug("Recalculate - Cuota En Revisión -> {}", cuotaEnRevision.jsonify());
        var cuotaReferencia = resolveCuotaReferencia(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId, ahora);
        log.debug("Recalculate - Cuota Referencia -> {}", cuotaReferencia.jsonify());

        // Saneamiento: normaliza los importes (importeN = importeNOriginal * porcentaje / 100) antes de recalcular.
        // Debe alcanzar a la cuota de referencia porque resolveImporteReferencia usa referencia.importe1.
        var chequeraSerie = chequeraSerieService.findByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        persistirSiCorregida(cuotaEnRevision, sanitize(cuotaEnRevision, chequeraSerie));
        persistirSiCorregida(cuotaReferencia, sanitize(cuotaReferencia, chequeraSerie));
        log.debug("Recalculate - Cuota En Revisión saneada -> {}", cuotaEnRevision.jsonify());
        log.debug("Recalculate - Cuota Referencia saneada -> {}", cuotaReferencia.jsonify());

        var importeReferencia = resolveImporteReferencia(cuotaEnRevision, cuotaReferencia);
        log.debug("\n\nImporte Referencia -> {}\n\n", importeReferencia);
        var fechaReferencia = Tool.firstTime(ahora).plusDays(plazo);
        cuotaEnRevision.setImporte3(importeReferencia);
        cuotaEnRevision.setVencimiento3(fechaReferencia);
        recalcularCodigoBarras(cuotaEnRevision);
        log.debug("Cuota nueva: {}", cuotaEnRevision.jsonify());

        // El resultado del recálculo (importe3/vencimiento3) NO se persiste acá: lo guarda el cliente/otro proceso.
        return cuotaEnRevision;
    }

    /**
     * El resultado del recálculo se devuelve al cliente para que lo guarde; el código de barras
     * tiene que viajar ya consistente con el nuevo importe3/vencimiento3.
     */
    private void recalcularCodigoBarras(ChequeraCuota chequeraCuota) {
        if (!tieneDatosParaCodigoBarras(chequeraCuota)) {
            return;
        }
        String codigoBarras = updateBarrasUseCase.calculateCodigoBarras(chequeraCuota);
        chequeraCuota.setCodigoBarras(codigoBarras);
        chequeraCuota.setI2Of5(CodigoI2of5.codificar(codigoBarras));
    }

    /**
     * El código de barras incluye identificación completa de la cuota. Las cuotas sintéticas
     * armadas desde {@code lectivo_cuota} pueden no tener todos esos datos; en ese caso se omite
     * el cálculo en lugar de fallar con {@code DecimalFormat.format(null)}.
     */
    private boolean tieneDatosParaCodigoBarras(ChequeraCuota chequeraCuota) {
        return chequeraCuota.getFacultadId() != null
                && chequeraCuota.getTipoChequeraId() != null
                && chequeraCuota.getChequeraSerieId() != null
                && chequeraCuota.getProductoId() != null
                && chequeraCuota.getCuotaId() != null
                && chequeraCuota.getMes() != null
                && chequeraCuota.getAnho() != null
                && chequeraCuota.getImporte1() != null
                && chequeraCuota.getImporte2() != null
                && chequeraCuota.getImporte3() != null
                && chequeraCuota.getImporte1().compareTo(BigDecimal.ZERO) > 0
                && chequeraCuota.getVencimiento1() != null
                && chequeraCuota.getVencimiento2() != null
                && chequeraCuota.getVencimiento3() != null;
    }

    private boolean sanitize(ChequeraCuota chequeraCuota, ChequeraSerie chequeraSerie) {
        return sanitizeChequeraCuotaArancelUseCase.sanitize(chequeraCuota, chequeraSerie.getArancelTipoId(),
                chequeraSerie.getLectivoId(), chequeraSerie.getBecaPorcentaje());
    }

    private void persistirSiCorregida(ChequeraCuota chequeraCuota, boolean corregida) {
        if (!corregida || !esPersistible(chequeraCuota)) {
            return;
        }
        chequeraCuotaService.saveAll(List.of(chequeraCuota));
    }

    private boolean esPersistible(ChequeraCuota chequeraCuota) {
        // Sólo filas reales y no históricas (no pagadas, bajas, compensadas ni manuales).
        return chequeraCuota.getChequeraCuotaId() != null
                && !activo(chequeraCuota.getPagado())
                && !activo(chequeraCuota.getBaja())
                && !activo(chequeraCuota.getCompensada())
                && !activo(chequeraCuota.getManual());
    }

    private boolean activo(Byte flag) {
        return flag != null && flag != 0;
    }

    private ChequeraCuota findCuotaEnRevision(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId, OffsetDateTime ahora) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.findCuotaEnRevision\n\n");
        try {
            var cuotaEnRevision = chequeraCuotaService.findByUnique(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId);
            log.debug("Cuota en revision: {}", cuotaEnRevision.jsonify());
            return cuotaEnRevision;
        } catch (ChequeraCuotaException e) {
            log.error(e.getMessage());
            return findCuotaEnRevisionFromLectivo(chequeraSerieId, facultadId, tipoChequeraId, productoId, alternativaId, cuotaId, ahora);
        }
    }

    private ChequeraCuota findCuotaEnRevisionFromLectivo(Long chequeraSerieId, Integer facultadId, Integer tipoChequeraId, Integer productoId, Integer alternativaId, Integer cuotaId, OffsetDateTime ahora) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.findCuotaEnRevisionFromLectivo\n\n");
        var lectivo = lectivoService.findByFecha(ahora);
        var lectivoCuota = lectivoCuotaService.findCuotaByFecha(facultadId, lectivo.getLectivoId(), tipoChequeraId, productoId, alternativaId, ahora);
        log.debug("LectivoCuota: {}", lectivoCuota.jsonify());
        return buildChequeraCuotaFromLectivo(chequeraSerieId, facultadId, tipoChequeraId, productoId, alternativaId, cuotaId, lectivoCuota);
    }

    private ChequeraCuota resolveCuotaReferencia(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId, OffsetDateTime ahora) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.resolveCuotaReferencia\n\n");
        try {
            var cuotaReferencia = chequeraCuotaService.getCuotaActual(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, ahora);
            log.debug("Cuota referencia: {}", cuotaReferencia.jsonify());
            return cuotaReferencia;
        } catch (ChequeraCuotaException e) {
            var lectivo = lectivoService.findByFecha(ahora);
            LectivoCuota lectivoCuota;
            try {
                lectivoCuota = lectivoCuotaService.findCuotaByFecha(facultadId, lectivo.getLectivoId(), tipoChequeraId, productoId, alternativaId, ahora);
                log.debug("LectivoCuota: {}", lectivoCuota.jsonify());
            } catch (LectivoCuotaException ex) {
                log.error("No hay LectivoCuota de referencia");
                lectivoCuota = LectivoCuota.builder()
                        .importe1(BigDecimal.ZERO)
                        .importe2(BigDecimal.ZERO)
                        .importe3(BigDecimal.ZERO)
                        .build();
            }
            return buildChequeraCuotaFromLectivo(chequeraSerieId, facultadId, tipoChequeraId, productoId, alternativaId, cuotaId, lectivoCuota);
        }
    }

    private BigDecimal resolveImporteReferencia(ChequeraCuota cuotaEnRevision, ChequeraCuota cuotaReferencia) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.resolveImporteReferencia\n\n");
        var importeBase = cuotaReferencia.getImporte1();
        if (cuotaEnRevision.getImporte3().compareTo(importeBase) > 0) {
            return cuotaEnRevision.getImporte3();
        }
        return importeBase;
    }

    private ChequeraCuota buildChequeraCuotaFromLectivo(Long chequeraSerieId, Integer facultadId, Integer tipoChequeraId, Integer productoId, Integer alternativaId, Integer cuotaId, LectivoCuota lectivoCuota) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.buildChequeraCuotaFromLectivo\n\n");
        var cuotaGenerada = ChequeraCuota.builder()
                .chequeraSerieId(chequeraSerieId)
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .productoId(productoId)
                .alternativaId(alternativaId)
                .cuotaId(cuotaId)
                .mes(lectivoCuota.getMes())
                .anho(lectivoCuota.getAnho())
                .tramoId(lectivoCuota.getTramoId())
                .importe1(lectivoCuota.getImporte1())
                .importe1Original(lectivoCuota.getImporte1())
                .vencimiento1(lectivoCuota.getVencimiento1())
                .importe2(lectivoCuota.getImporte2())
                .importe2Original(lectivoCuota.getImporte2())
                .vencimiento2(lectivoCuota.getVencimiento2())
                .importe3(lectivoCuota.getImporte3())
                .importe3Original(lectivoCuota.getImporte3())
                .vencimiento3(lectivoCuota.getVencimiento3())
                .build();
        log.debug("CuotaGenerada: {}", cuotaGenerada.jsonify());
        return cuotaGenerada;
    }

}
