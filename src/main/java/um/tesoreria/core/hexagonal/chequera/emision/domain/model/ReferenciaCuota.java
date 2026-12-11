package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import java.math.BigDecimal;

/**
 * Resultado de resolver la cuota de referencia de una P.A.
 *
 * @param chequeraCuotaId id de la cuota real; {@code null} si la referencia salió del diseño
 * @param key             clave de la cuota real o {@code diseno:...}
 * @param regla           MISMO_PRODUCTO | ARANCEL_50 | SIN_REFERENCIA
 * @param origen          MISMA_SERIE | DISENO | SIN_REFERENCIA
 * @param valor           importe de referencia ya saneado (beca + arancel)
 */
public record ReferenciaCuota(
        Long chequeraCuotaId,
        String key,
        String regla,
        String origen,
        BigDecimal valor) {

    public static final String REGLA_SIN_REFERENCIA = "SIN_REFERENCIA";
    public static final String ORIGEN_SIN_REFERENCIA = "SIN_REFERENCIA";

    public static ReferenciaCuota sinReferencia() {
        return new ReferenciaCuota(null, null, REGLA_SIN_REFERENCIA, ORIGEN_SIN_REFERENCIA,
                BigDecimal.ZERO);
    }

    public boolean presente() {
        return !REGLA_SIN_REFERENCIA.equals(regla);
    }
}
