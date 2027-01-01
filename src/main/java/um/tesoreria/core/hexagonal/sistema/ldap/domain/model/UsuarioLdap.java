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
public class UsuarioLdap {

    private Long usuarioId;
    @Builder.Default
    private BigDecimal documento = BigDecimal.ZERO;
    @Builder.Default
    private String evento = "";
    @Builder.Default
    private String estado = "";
    @Builder.Default
    private String facultad = "";

}
