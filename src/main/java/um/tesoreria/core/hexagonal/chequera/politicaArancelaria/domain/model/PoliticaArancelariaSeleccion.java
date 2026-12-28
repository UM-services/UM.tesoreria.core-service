package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import java.math.BigDecimal;

public record PoliticaArancelariaSeleccion(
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

    public Integer arancelTipoSeleccionado() {
        return arancelTipoId != null ? arancelTipoId : arancelTipoSerieId;
    }

    public String selectedKey() {
        return facultadId + "." + tipoChequeraId + "." + chequeraSerieId + "." + productoId + "."
                + alternativaId + "." + cuotaId;
    }
}
