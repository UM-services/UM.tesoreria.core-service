package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto;

/** Filtros de una corrida masiva. */
public record PoliticaArancelariaMasivaRequest(
        Integer lectivoId,
        Integer facultadId,
        Integer geograficaId,
        Boolean dryRun) {
}
