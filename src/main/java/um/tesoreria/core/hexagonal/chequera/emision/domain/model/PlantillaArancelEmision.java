package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Fila de plantilla de arancel usada al completar un borrador.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlantillaArancelEmision {

    private Integer facultadId;
    private Integer lectivoId;
    private Integer tipoChequeraId;
    private Integer arancelTipoId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private Integer mes;
    private Integer anho;
    private BigDecimal porcentaje;
    private OffsetDateTime vencimiento1;
    private BigDecimal importe1;
    private BigDecimal importe1original;
    private OffsetDateTime vencimiento2;
    private BigDecimal importe2;
    private BigDecimal importe2original;
    private OffsetDateTime vencimiento3;
    private BigDecimal importe3;
    private BigDecimal importe3original;
}
