package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import java.math.BigDecimal;

/**
 * Datos de la cuota que se está por P.A. y que el resolvedor necesita para buscar la referencia.
 *
 * <p>No contiene la cuota en sí: sólo su identidad y los datos de arancel/beca del alumno. La
 * referencia se busca en cuotas reales o, como fallback, en el diseño del lectivo corriente.</p>
 */
public record SeleccionReferencia(
        BigDecimal personaId,
        Integer documentoId,
        Integer facultadId,
        Integer tipoChequeraId,
        Integer alternativaId,
        Long chequeraSerieId,
        Integer productoId,
        Integer cuotaId,
        Integer arancelTipoId,
        Integer arancelTipoSerieId,
        BigDecimal becaPorcentaje) {

    /** Arancel tipo de la cuota, con fallback al de la serie (el legacy usa el de la serie). */
    public Integer arancelTipoSeleccionado() {
        return arancelTipoId != null ? arancelTipoId : arancelTipoSerieId;
    }

    /**
     * Clave completa de la cuota seleccionada, con el mismo formato que
     * {@code ChequeraCuota.cuotaKey()}. Sirve para excluirla de las candidatas reales.
     */
    public String selectedKey() {
        return facultadId + "." + tipoChequeraId + "." + chequeraSerieId + "." + productoId + "."
                + alternativaId + "." + cuotaId;
    }
}
