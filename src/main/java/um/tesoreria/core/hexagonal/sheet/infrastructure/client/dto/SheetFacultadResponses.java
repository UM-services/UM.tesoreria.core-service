package um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public final class SheetFacultadResponses {
    private SheetFacultadResponses() {
    }

    public record BajaFacultadResponse(OffsetDateTime fecha) {
    }

    public record PreTurnoResponse(Integer facultadId, Integer lectivoId, Integer geograficaId,
                                   Integer turnoId, String nombre) {
    }

    public record InscriptoCursoResponse(Integer facultadId, Integer planId, Integer carreraId,
                                         Integer curso, Integer geograficaId, Byte provisoria,
                                         Integer cantidad, Integer bajas, Integer egresos) {
    }

    public record LegajoKeyFacultadResponse(Long legajoId, BigDecimal personaId, Integer documentoId,
                                            Integer facultadId, Integer geograficaId, Long numerolegajo,
                                            Integer lectivoId, OffsetDateTime fecha, Integer planId,
                                            Integer carreraId, String contrasenha, Byte intercambio,
                                            String personakey) {
    }

    public record PersonaKeyFacultadResponse(Long uniqueId, BigDecimal personaId, Integer documentoId,
                                             String apellido, String nombre, String sexo,
                                             Integer profesionId, String mascara, String unified) {
    }

    public record PreunivCarreraResponse(Long preinscripcionId, Integer facultadId, Integer lectivoId,
                                         Integer geograficaId, Integer turnoId, BigDecimal personaId,
                                         Integer documentoId, Integer planId, Integer carreraId) {
    }

    public record PreunivMatricResumenResponse(Integer facultadId, Integer lectivoId, Integer planId,
                                               Integer carreraId, Integer geograficaId, Integer turnoId,
                                               Integer cantidad) {
    }

    public record PreunivResumenResponse(Integer facultadId, Integer lectivoId, Integer planId,
                                         Integer carreraId, Integer geograficaId, Integer turnoId,
                                         Integer cantidad) {
    }

    public record InscripcionFacultadResponse(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                              Integer lectivoId, OffsetDateTime fecha, Integer curso,
                                              Integer planId, Integer carreraId, Integer geograficaId) {
    }

    public record PlanFacultadResponse(Integer facultadId, Integer planId, String nombre) {
    }

    public record CarreraFacultadResponse(Integer facultadId, Integer planId, Integer carreraId,
                                          String nombre) {
    }
}
