package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto;

/** Documento opcional y modo dry-run para el endpoint manual. */
public record PoliticaArancelariaPersonaRequest(Integer documentoId, Boolean dryRun) {
}
