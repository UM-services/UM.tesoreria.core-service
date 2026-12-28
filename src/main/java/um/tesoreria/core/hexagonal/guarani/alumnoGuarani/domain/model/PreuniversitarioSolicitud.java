package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model;

import java.math.BigDecimal;

public record PreuniversitarioSolicitud(
        AlumnoGuarani alumnoGuarani,
        Integer responsableAcademica,
        BigDecimal personaId,
        Integer documentoId) {
}
