package um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.web.dto;

import java.math.BigDecimal;

public record PersonaBeneficiarioPersonaResponse(
        Long uniqueId,
        BigDecimal personaId,
        String numeroPrefijo,
        String numeroPosfijo,
        Integer documentoId,
        String apellido,
        String nombre,
        String sexo,
        Byte primero,
        String cuit,
        String cbu,
        String password,
        Byte hpum,
        Long guaraniPersona,
        String apellidoNombre) {
}
