package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.SanitizeChequeraCuotaArancelUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCalculoGateway;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaCuotaGateway;
import um.tesoreria.core.util.CodigoI2of5;

import java.math.BigDecimal;

/**
 * Sanea los importes de una cuota aplicando la beca de la serie y el porcentaje de arancel
 * parcial, y emite el diagnóstico de consistencia contra el diseño ({@code lectivo_cuota}).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SanitizeChequeraCuotaArancelUseCaseImpl implements SanitizeChequeraCuotaArancelUseCase {

    private static final BigDecimal PORCENTAJE_COMPLETO = new BigDecimal("100");

    private final PoliticaArancelariaCalculoGateway calculoGateway;
    private final PoliticaArancelariaCuotaGateway cuotaGateway;

    @Override
    public boolean sanitize(PoliticaArancelariaCuota chequeraCuota, Integer serieArancelTipoId, Integer lectivoId,
                            BigDecimal becaPorcentaje) {
        if (chequeraCuota == null) {
            return false;
        }

        var arancelTipoId = chequeraCuota.getArancelTipoId() != null ? chequeraCuota.getArancelTipoId()
                : serieArancelTipoId;
        var porcentaje = resolvePorcentaje(arancelTipoId, chequeraCuota.getProductoId());

        diagnosticar(chequeraCuota, lectivoId);

        var importe1Anterior = chequeraCuota.getImporte1();
        var importe2Anterior = chequeraCuota.getImporte2();
        var importe3Anterior = chequeraCuota.getImporte3();

        chequeraCuota.aplicarBecaYPorcentajeArancel(becaPorcentaje, porcentaje);

        var corregida = cambio(importe1Anterior, chequeraCuota.getImporte1())
                || cambio(importe2Anterior, chequeraCuota.getImporte2())
                || cambio(importe3Anterior, chequeraCuota.getImporte3());
        if (corregida) {
            log.warn("Sanitize - cuota {} corregida: arancelTipoId={} porcentaje={} beca={} importes=[{}, {}, {}] -> [{}, {}, {}]",
                    chequeraCuota.cuotaKey(), arancelTipoId, porcentaje, becaPorcentaje,
                    importe1Anterior, importe2Anterior, importe3Anterior,
                    chequeraCuota.getImporte1(), chequeraCuota.getImporte2(), chequeraCuota.getImporte3());
        }
        recalcularCodigoBarras(chequeraCuota);

        return corregida;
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

    private BigDecimal resolvePorcentaje(Integer arancelTipoId, Integer productoId) {
        if (arancelTipoId == null || productoId == null) {
            return PORCENTAJE_COMPLETO;
        }
        var porcentaje = calculoGateway.findPorcentaje(arancelTipoId, productoId).orElse(null);
        if (porcentaje == null) {
            log.warn("Sanitize - inconsistencia: sin arancel_porcentaje para arancelTipoId={} productoId={} -> 100%",
                    arancelTipoId, productoId);
            return PORCENTAJE_COMPLETO;
        }
        return porcentaje;
    }

    private void diagnosticar(PoliticaArancelariaCuota chequeraCuota, Integer lectivoId) {
        if (lectivoId == null || chequeraCuota.getProductoId() == null || chequeraCuota.getCuotaId() == null) {
            return;
        }
        var diseno = calculoGateway.findLectivoCuotaByUniqueKey(chequeraCuota.getFacultadId(),
                lectivoId, chequeraCuota.getTipoChequeraId(), chequeraCuota.getProductoId(),
                chequeraCuota.getAlternativaId(), chequeraCuota.getCuotaId()).orElse(null);
        if (diseno == null) {
            log.warn("Sanitize - inconsistencia: no existe lectivo_cuota para cuota {}", chequeraCuota.cuotaKey());
            return;
        }
        compararBase(chequeraCuota, 1, chequeraCuota.getImporte1Original(), diseno.getImporte1());
        compararBase(chequeraCuota, 2, chequeraCuota.getImporte2Original(), diseno.getImporte2());
        compararBase(chequeraCuota, 3, chequeraCuota.getImporte3Original(), diseno.getImporte3());
    }

    private void compararBase(PoliticaArancelariaCuota chequeraCuota, int vencimiento, BigDecimal original,
                              BigDecimal diseno) {
        if (original == null || diseno == null || original.compareTo(diseno) == 0) {
            return;
        }
        log.warn("Sanitize - inconsistencia de base cuota={} vencimiento={} original={} diseno(lectivo_cuota)={} diferencia={}",
                chequeraCuota.cuotaKey(), vencimiento, original, diseno, original.subtract(diseno));
    }

    private boolean cambio(BigDecimal anterior, BigDecimal actual) {
        if (anterior == null && actual == null) {
            return false;
        }
        if (anterior == null || actual == null) {
            return true;
        }
        return anterior.compareTo(actual) != 0;
    }

}
