package um.tesoreria.core.hexagonal.contratos.contrato.domain.model;

import java.math.BigDecimal;

public record ContratoPersonaData(Long uniqueId, BigDecimal personaId, Integer documentoId, String apellido,
                                  String nombre, String sexo, String cuit, String cbu) {
}
