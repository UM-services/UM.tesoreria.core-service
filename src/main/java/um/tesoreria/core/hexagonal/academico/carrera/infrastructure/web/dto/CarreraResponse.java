package um.tesoreria.core.hexagonal.academico.carrera.infrastructure.web.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarreraResponse {
    private Long uniqueId;
    private Integer facultadId;
    private Integer planId;
    private Integer carreraId;
    private String nombre;
    private String iniciales;
    private String titulo;
    private byte trabajofinal;
    private String resolucion;
    private byte chequeraunica;
    private Integer bloqueId;
    private int obligatorias;
    private int optativas;
    private byte vigente;
}
