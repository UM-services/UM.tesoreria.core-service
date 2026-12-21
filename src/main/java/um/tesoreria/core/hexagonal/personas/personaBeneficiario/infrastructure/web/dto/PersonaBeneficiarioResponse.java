package um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PersonaBeneficiarioResponse(
        Long personaBeneficiarioId,
        Long personaUniqueId,
        BigDecimal documento,
        String apellidoNombre,
        String cuit,
        String cbu,
        LocalDateTime created,
        LocalDateTime updated,
        PersonaBeneficiarioPersonaResponse persona) {
}
