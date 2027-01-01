package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaLectivoCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSerie;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.RecalculateCuotaByUniqueIndexUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.SanitizeChequeraCuotaArancelUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCalculoGateway;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCuotaGateway;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaSerieGateway;
import um.tesoreria.core.util.CodigoI2of5;
import um.tesoreria.core.util.Tool;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class RecalculateCuotaByUniqueIndexUseCaseImpl implements RecalculateCuotaByUniqueIndexUseCase {

    private final PoliticaArancelariaCuotaGateway cuotaGateway;
    private final PoliticaArancelariaSerieGateway serieGateway;
    private final PoliticaArancelariaCalculoGateway calculoGateway;
    private final SanitizeChequeraCuotaArancelUseCase sanitizeChequeraCuotaArancelUseCase;

    @Override
    public PoliticaArancelariaCuota recalculateCuota(Integer facultadId, Integer tipoChequeraId,
                                                     Long chequeraSerieId, Integer productoId,
                                                     Integer alternativaId, Integer cuotaId, Integer plazo) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.recalculateCuota\n\n");
        var ahora = OffsetDateTime.now();
        var cuotaEnRevision = findCuotaEnRevision(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                alternativaId, cuotaId, ahora);
        if (cuotaEnRevision.getVencimiento3().isAfter(ahora)) {
            return cuotaEnRevision;
        }
        log.debug("Recalculate - Cuota En Revisión -> {}", cuotaEnRevision);
        var cuotaReferencia = resolveCuotaReferencia(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                alternativaId, cuotaId, ahora);
        log.debug("Recalculate - Cuota Referencia -> {}", cuotaReferencia);

        var chequeraSerie = serieGateway.findByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new IllegalStateException(
                        "Cannot find ChequeraSerie " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId));
        persistirSiCorregida(cuotaEnRevision, sanitize(cuotaEnRevision, chequeraSerie));
        persistirSiCorregida(cuotaReferencia, sanitize(cuotaReferencia, chequeraSerie));
        log.debug("Recalculate - Cuota En Revisión saneada -> {}", cuotaEnRevision);
        log.debug("Recalculate - Cuota Referencia saneada -> {}", cuotaReferencia);

        var importeReferencia = resolveImporteReferencia(cuotaEnRevision, cuotaReferencia);
        log.debug("\n\nImporte Referencia -> {}\n\n", importeReferencia);
        var fechaReferencia = Tool.firstTime(ahora).plusDays(plazo);
        cuotaEnRevision.setImporte3(importeReferencia);
        cuotaEnRevision.setVencimiento3(fechaReferencia);
        recalcularCodigoBarras(cuotaEnRevision);
        log.debug("Cuota nueva: {}", cuotaEnRevision);

        return cuotaEnRevision;
    }

    private void recalcularCodigoBarras(PoliticaArancelariaCuota chequeraCuota) {
        if (!tieneDatosParaCodigoBarras(chequeraCuota)) {
            return;
        }
        String codigoBarras = cuotaGateway.calcularCodigoBarras(chequeraCuota);
        chequeraCuota.setCodigoBarras(codigoBarras);
        chequeraCuota.setI2Of5(CodigoI2of5.codificar(codigoBarras));
    }

    private boolean tieneDatosParaCodigoBarras(PoliticaArancelariaCuota chequeraCuota) {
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

    private boolean sanitize(PoliticaArancelariaCuota chequeraCuota, PoliticaArancelariaSerie chequeraSerie) {
        return sanitizeChequeraCuotaArancelUseCase.sanitize(chequeraCuota, chequeraSerie.getArancelTipoId(),
                chequeraSerie.getLectivoId(), chequeraSerie.getBecaPorcentaje());
    }

    private void persistirSiCorregida(PoliticaArancelariaCuota chequeraCuota, boolean corregida) {
        if (!corregida || !esPersistible(chequeraCuota)) {
            return;
        }
        cuotaGateway.saveAll(List.of(chequeraCuota));
    }

    private boolean esPersistible(PoliticaArancelariaCuota chequeraCuota) {
        return chequeraCuota.getChequeraCuotaId() != null
                && !activo(chequeraCuota.getPagado())
                && !activo(chequeraCuota.getBaja())
                && !activo(chequeraCuota.getCompensada())
                && !activo(chequeraCuota.getManual());
    }

    private boolean activo(Byte flag) {
        return flag != null && flag != 0;
    }

    private PoliticaArancelariaCuota findCuotaEnRevision(Integer facultadId, Integer tipoChequeraId,
                                                         Long chequeraSerieId, Integer productoId,
                                                         Integer alternativaId, Integer cuotaId,
                                                         OffsetDateTime ahora) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.findCuotaEnRevision\n\n");
        var cuotaEnRevision = cuotaGateway.findByUnique(facultadId, tipoChequeraId, chequeraSerieId,
                productoId, alternativaId, cuotaId).orElse(null);
        if (cuotaEnRevision != null) {
            log.debug("Cuota en revision: {}", cuotaEnRevision);
            return cuotaEnRevision;
        }
        log.error("Cannot find ChequeraCuota {}/{}/{}/{}/{}/{}", facultadId, tipoChequeraId,
                chequeraSerieId, productoId, alternativaId, cuotaId);
        return findCuotaEnRevisionFromLectivo(chequeraSerieId, facultadId, tipoChequeraId, productoId,
                alternativaId, cuotaId, ahora);
    }

    private PoliticaArancelariaCuota findCuotaEnRevisionFromLectivo(Long chequeraSerieId, Integer facultadId,
                                                                    Integer tipoChequeraId, Integer productoId,
                                                                    Integer alternativaId, Integer cuotaId,
                                                                    OffsetDateTime ahora) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.findCuotaEnRevisionFromLectivo\n\n");
        var lectivoId = calculoGateway.findLectivoIdByFecha(ahora);
        var lectivoCuota = calculoGateway.findLectivoCuotaPorFecha(facultadId, lectivoId, tipoChequeraId,
                productoId, alternativaId, ahora)
                .orElseThrow(() -> new IllegalStateException("Cannot find LectivoCuota " + facultadId + "/"
                        + lectivoId + "/" + tipoChequeraId + "/" + productoId + "/" + alternativaId));
        log.debug("LectivoCuota: {}", lectivoCuota);
        return buildChequeraCuotaFromLectivo(chequeraSerieId, facultadId, tipoChequeraId, productoId,
                alternativaId, cuotaId, lectivoCuota);
    }

    private PoliticaArancelariaCuota resolveCuotaReferencia(Integer facultadId, Integer tipoChequeraId,
                                                            Long chequeraSerieId, Integer productoId,
                                                            Integer alternativaId, Integer cuotaId,
                                                            OffsetDateTime ahora) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.resolveCuotaReferencia\n\n");
        var cuotaReferencia = cuotaGateway.findCuotaActual(facultadId, tipoChequeraId, chequeraSerieId,
                productoId, alternativaId, ahora).orElse(null);
        if (cuotaReferencia != null) {
            log.debug("Cuota referencia: {}", cuotaReferencia);
            return cuotaReferencia;
        }
        var lectivoId = calculoGateway.findLectivoIdByFecha(ahora);
        var lectivoCuota = calculoGateway.findLectivoCuotaPorFecha(facultadId, lectivoId, tipoChequeraId,
                productoId, alternativaId, ahora).orElse(null);
        if (lectivoCuota == null) {
            log.error("No hay LectivoCuota de referencia");
            lectivoCuota = PoliticaArancelariaLectivoCuota.builder()
                    .importe1(BigDecimal.ZERO)
                    .importe2(BigDecimal.ZERO)
                    .importe3(BigDecimal.ZERO)
                    .build();
        } else {
            log.debug("LectivoCuota: {}", lectivoCuota);
        }
        return buildChequeraCuotaFromLectivo(chequeraSerieId, facultadId, tipoChequeraId, productoId,
                alternativaId, cuotaId, lectivoCuota);
    }

    private BigDecimal resolveImporteReferencia(PoliticaArancelariaCuota cuotaEnRevision,
                                                PoliticaArancelariaCuota cuotaReferencia) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.resolveImporteReferencia\n\n");
        var importeBase = cuotaReferencia.getImporte1();
        if (cuotaEnRevision.getImporte3().compareTo(importeBase) > 0) {
            return cuotaEnRevision.getImporte3();
        }
        return importeBase;
    }

    private PoliticaArancelariaCuota buildChequeraCuotaFromLectivo(Long chequeraSerieId, Integer facultadId,
                                                                   Integer tipoChequeraId, Integer productoId,
                                                                   Integer alternativaId, Integer cuotaId,
                                                                   PoliticaArancelariaLectivoCuota lectivoCuota) {
        log.debug("\n\nProcessing RecalculateCuotaByUniqueIndexUseCaseImpl.buildChequeraCuotaFromLectivo\n\n");
        var cuotaGenerada = PoliticaArancelariaCuota.builder()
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
        log.debug("CuotaGenerada: {}", cuotaGenerada);
        return cuotaGenerada;
    }

}
