package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model;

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
public class GeograficaResumen {
    private Integer geograficaId;
    private String nombre;
    private Byte sinChequera;
}
