package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CursoCargoContratadoRequest {

    private Long cursoCargoContratadoId;
    private Long cursoId;
    private Integer anho;
    private Integer mes;
    private Long contratoId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer cargoTipoId;
    private BigDecimal horasSemanales;
    private BigDecimal horasTotales;
    private Integer designacionTipoId;
    private Integer categoriaId;
    private Long cursoCargoNovedadId;
    private Byte acreditado;
    private LocalDateTime created;
    private LocalDateTime updated;

}
