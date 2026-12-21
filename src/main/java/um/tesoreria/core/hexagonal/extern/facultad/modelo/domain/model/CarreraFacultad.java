package um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarreraFacultad {

    private Integer facultadId;
    private Integer planId;
    private Integer carreraId;
    private Long uniqueId;
    private String nombre;
    private String iniciales;
    private String titulo;
    private Byte trabajoFinal;
    private String resolucion;
    private Byte chequeraUnica;
    private Integer bloqueId;
    private Integer obligatorias;
    private Integer optativas;
    private Byte vigente;

    public String getCarreraKey() {
        return String.valueOf(facultadId) + "." + planId + "." + carreraId;
    }

}
