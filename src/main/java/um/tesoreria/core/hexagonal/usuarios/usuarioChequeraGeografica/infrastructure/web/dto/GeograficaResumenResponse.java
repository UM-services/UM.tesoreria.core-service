package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.web.dto;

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
public class GeograficaResumenResponse {
    private Integer geograficaId;
    private String nombre;
    private Byte sinChequera;
}
