package um.tesoreria.core.hexagonal.sistema.ldap.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfoLdap {

    private BigDecimal personaId;
    private String dominio;
    private String emailInstitucional;
    private String apellido;
    private String nombre;

}
