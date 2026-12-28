package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Proyección liviana de una cuota para el cálculo de deuda por persona: sólo los campos
 * escalares necesarios y el nombre del producto. No expone entidades ni asociaciones JPA,
 * de modo que su uso no depende de una sesión de Hibernate abierta.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraCuotaDeudaPersona {

    private Long chequeraCuotaId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private Integer mes;
    private Integer anho;
    private OffsetDateTime vencimiento1;
    private BigDecimal importe1;
    private Byte pagado;
    private Byte baja;
    private Byte compensada;
    private String productoNombre;
}
