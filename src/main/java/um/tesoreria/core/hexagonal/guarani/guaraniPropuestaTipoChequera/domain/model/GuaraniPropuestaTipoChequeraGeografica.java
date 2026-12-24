package um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuaraniPropuestaTipoChequeraGeografica {

    private Integer geograficaId;
    private String nombre;
    private Byte sinChequera;

}
