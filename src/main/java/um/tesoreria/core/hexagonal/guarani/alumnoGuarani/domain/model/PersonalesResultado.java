package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model;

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
public class PersonalesResultado {

    private Boolean result;
    private PersonalesPersona persona;
    private PersonalesDomicilio domicilio;

}
