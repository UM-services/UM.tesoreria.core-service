package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

/** Filtro de la consulta paginada del detalle de una corrida. */
public record PoliticaArancelariaDetalleFiltro(
        PoliticaArancelariaTareaEstado estado,
        Long afterDetalleId,
        Integer size) {

    public static PoliticaArancelariaDetalleFiltro first() {
        return new PoliticaArancelariaDetalleFiltro(null, 0L, 200);
    }
}
