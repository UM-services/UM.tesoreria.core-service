package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacultadLectivoSedePk implements Serializable {

    private static final long serialVersionUID = 4009660432512275898L;

    private Integer facultadId;
    private Integer lectivoId;
    private Integer geograficaId;
}
