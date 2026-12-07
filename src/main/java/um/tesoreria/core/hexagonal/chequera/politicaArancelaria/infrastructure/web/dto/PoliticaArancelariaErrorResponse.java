package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto;

/** Error de negocio de la P.A. masiva. */
public record PoliticaArancelariaErrorResponse(String status, String error, String message) {
}
