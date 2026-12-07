package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;

/** Filtro paginado del detalle de una corrida. */
public record PoliticaArancelariaDetalleRequest(
        PoliticaArancelariaTareaEstado estado,
        Long afterDetalleId,
        Integer size) {
}
