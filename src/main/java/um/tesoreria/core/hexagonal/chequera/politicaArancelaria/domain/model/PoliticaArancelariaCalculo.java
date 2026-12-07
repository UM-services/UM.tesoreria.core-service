package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Resultado del cálculo puro de P.A. para una cuota. */
public record PoliticaArancelariaCalculo(
        BigDecimal importe3Saneado,
        BigDecimal valorReferencia,
        BigDecimal importe3Propuesto,
        OffsetDateTime vencimiento3Propuesto,
        String referenciaKey,
        String regla) {
}
