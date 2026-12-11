package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Copia acotada de una cuota real ({@code chequera_cuota}) para el cálculo de la P.A.
 *
 * <p>Incluye los datos de la serie que hacen al valor: arancel tipo y beca. Así el cálculo no
 * necesita la entidad real ni acoplarse a otro slice en la capa de dominio.</p>
 */
public record ReferenciaCuotaReal(
        Long chequeraCuotaId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer productoId,
        Integer alternativaId,
        Integer cuotaId,
        OffsetDateTime vencimiento1,
        OffsetDateTime vencimiento2,
        BigDecimal importe1Original,
        BigDecimal importe1,
        Integer arancelTipoId,
        BigDecimal becaPorcentaje) {

    /** Misma clave que {@code ChequeraCuota.cuotaKey()}. */
    public String key() {
        return facultadId + "." + tipoChequeraId + "." + chequeraSerieId + "." + productoId + "."
                + alternativaId + "." + cuotaId;
    }
}
