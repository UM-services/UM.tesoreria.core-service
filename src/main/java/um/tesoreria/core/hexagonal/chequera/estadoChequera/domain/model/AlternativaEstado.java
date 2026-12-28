package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlternativaEstado {

    private String titulo;
    private Integer cuotas;
}
