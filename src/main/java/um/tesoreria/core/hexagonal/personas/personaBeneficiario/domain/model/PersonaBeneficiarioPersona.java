package um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.model;

import java.math.BigDecimal;

public record PersonaBeneficiarioPersona(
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
