package um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.domain.model.GuaraniPropuestaTipoChequeraTipo;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuaraniPropuestaTipoChequeraResponse {
    private Integer guaraniPropuestaTipoChequeraId;
    private Integer propuestaGuarani;
    private Integer lectivoId;
    private Integer tipoChequeraId;
    private GuaraniPropuestaTipoChequeraTipo tipoChequera;
}
