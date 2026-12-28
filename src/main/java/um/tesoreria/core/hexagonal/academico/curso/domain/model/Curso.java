package um.tesoreria.core.hexagonal.academico.curso.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Curso {
    private Integer cursoId;
    private String nombre;
    private Integer claseChequeraId;
}
