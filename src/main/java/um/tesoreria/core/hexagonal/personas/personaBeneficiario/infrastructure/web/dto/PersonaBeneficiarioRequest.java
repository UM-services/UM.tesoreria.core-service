package um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.dto;

import java.math.BigDecimal;

public record PersonaBeneficiarioRequest(
        Long personaBeneficiarioId,
        Long personaUniqueId,
        BigDecimal documento,
        String apellidoNombre,
        String cuit,
        String cbu) {
}
