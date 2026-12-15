package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import java.math.BigDecimal;

/**
 * Tipo de chequera que el usuario puede elegir como referencia manual de la P.A.
 *
 * @param tipoChequeraId id del tipo candidato
 * @param nombre         nombre del tipo
 * @param sede           sede del tipo
 * @param alternativaId  alternativa usada (la de la cuota seleccionada)
 * @param valor          valor de referencia calculado para el producto/cuota seleccionados
 * @param disponible     true si el tipo tiene diseño actual y valor > 0
 */
public record TipoReferenciaCandidato(
        Integer tipoChequeraId,
        String nombre,
        String sede,
        Integer alternativaId,
        BigDecimal valor,
        boolean disponible) {
}
