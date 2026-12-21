package um.tesoreria.core.hexagonal.academico.curso.infrastructure.web.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CursoResponse {
    private Integer cursoId;
    private String nombre;
    private Integer claseChequeraId;
}
