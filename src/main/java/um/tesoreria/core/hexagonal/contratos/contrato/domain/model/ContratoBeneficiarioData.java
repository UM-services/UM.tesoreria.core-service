package um.tesoreria.core.hexagonal.contratos.contrato.domain.model;

import java.math.BigDecimal;

public record ContratoBeneficiarioData(BigDecimal documento, String apellidoNombre, String cuit, String cbu) {
}
