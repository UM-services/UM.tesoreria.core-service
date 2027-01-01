package um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlantillaArancel {
    private Integer facultadId;
    private Integer lectivoId;
    private Integer tipochequeraId;
    private Integer aranceltipoId;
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
