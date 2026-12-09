package um.tesoreria.core.hexagonal.consultas.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Fila del "Consolidado de Emisión de Chequeras". Agrupa por facultad, lectivo,
 * tipo de chequera y sede las métricas de emisión y cobro del período.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsolidadoEmisionChequera {

    private Integer facultadId;
    private String facultadNombre;

    private Integer lectivoId;
    private String lectivoNombre;

    private Integer tipoChequeraId;
    private String tipoChequeraNombre;

    private Integer geograficaId;
    private String geograficaNombre;

    private Long emitidas;
    private BigDecimal totalEmitido;
    private Long cobradas;
    private BigDecimal totalCobrado;

}
