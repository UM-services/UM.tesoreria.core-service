package um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionDetalleFacultad {

    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer facultadId;
    private Integer planId;
    private String materiaId;
    private Long inscripciondetalleId;
    private int cursoId = 0;
    private int periodoId = 0;
    private Integer divisionId;
    private byte recursa = 0;
    private byte imprimir = 0;
    private byte moroso = 0;
    private byte libre = 0;
    private byte condicional = 0;

}
