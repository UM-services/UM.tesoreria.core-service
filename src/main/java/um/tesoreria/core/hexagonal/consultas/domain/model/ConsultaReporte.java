package um.tesoreria.core.hexagonal.consultas.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Reporte tabular genérico: título, encabezados y filas. Las filas ya vienen
 * formateadas para mostrarse o exportarse.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultaReporte {

    private String titulo;
    private List<String> columnas;
    private List<List<Object>> filas;

}
