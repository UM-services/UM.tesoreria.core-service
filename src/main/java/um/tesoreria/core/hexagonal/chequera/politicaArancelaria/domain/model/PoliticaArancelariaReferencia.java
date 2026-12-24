package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import java.math.BigDecimal;

public record PoliticaArancelariaReferencia(
        Long chequeraCuotaId,
        String key,
        String regla,
        String origen,
        BigDecimal valor) {

    public static final String REGLA_SIN_REFERENCIA = "SIN_REFERENCIA";
    public static final String ORIGEN_SIN_REFERENCIA = "SIN_REFERENCIA";

    public static PoliticaArancelariaReferencia sinReferencia() {
        return new PoliticaArancelariaReferencia(null, null, REGLA_SIN_REFERENCIA, ORIGEN_SIN_REFERENCIA,
                BigDecimal.ZERO);
    }

    public boolean presente() {
        return !REGLA_SIN_REFERENCIA.equals(regla);
    }
}
