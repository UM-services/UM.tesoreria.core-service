package um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BajaFacultad {

    private Integer facultadId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Long bajaId;
    private byte definitiva = 0;
    private byte certificadoanaliticoparcial = 0;
    private byte libredeuda = 0;
    private byte previa = 0;
    private byte temporaria = 0;
    private String motivo;
    private OffsetDateTime fecha;

}
