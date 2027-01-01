package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PoliticaArancelariaReglas {

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private PoliticaArancelariaReglas() {
    }

    public static BigDecimal redondear2(BigDecimal importe) {
        if (importe == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return importe.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal aplicarPorcentaje(BigDecimal importe, BigDecimal porcentaje) {
        if (importe == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal pct = porcentaje == null ? CIEN : porcentaje;
        return redondear2(importe.multiply(pct).divide(CIEN, 6, RoundingMode.HALF_UP));
    }

    public static BigDecimal aplicarBecaYArancel(BigDecimal importeOriginal, BigDecimal beca, BigDecimal porcentajeArancel) {
        if (importeOriginal == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal fraccionBeca = beca == null ? BigDecimal.ZERO : beca;
        if (fraccionBeca.compareTo(BigDecimal.ZERO) < 0) {
            fraccionBeca = BigDecimal.ZERO;
        }
        BigDecimal neto = importeOriginal.multiply(BigDecimal.ONE.subtract(fraccionBeca));
        return aplicarPorcentaje(neto, porcentajeArancel);
    }

    public static BigDecimal becaAplicable(BigDecimal becaPorcentaje, Integer productoId) {
        if (productoId != null && productoId == 2) {
            return BigDecimal.ZERO;
        }
        return becaPorcentaje == null ? BigDecimal.ZERO : becaPorcentaje;
    }
}
