package um.tesoreria.core.hexagonal.personas.legajo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LegajoCarrera {
    private Long uniqueId;
    private Integer facultadId;
    private Integer planId;
    private Integer carreraId;

    @Builder.Default
    private String nombre = "";

    @Builder.Default
    private String iniciales = "";

    @Builder.Default
    private String titulo = "";

    @Builder.Default
    private byte trabajofinal = 0;

    @Builder.Default
    private String resolucion = "";

    @Builder.Default
    private byte chequeraunica = 0;
    private Integer bloqueId;

    @Builder.Default
    private int obligatorias = 0;

    @Builder.Default
    private int optativas = 0;

    @Builder.Default
    private byte vigente = 0;

    public String getCarreraKey() {
        return this.facultadId.toString() + "." + this.planId + "." + this.carreraId;
    }
}
