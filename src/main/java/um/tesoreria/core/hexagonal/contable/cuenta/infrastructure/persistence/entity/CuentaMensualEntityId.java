package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class CuentaMensualEntityId implements Serializable {
    private static final long serialVersionUID = 1L;
    private BigDecimal cuenta;
    private Integer anho;
    private Integer mes;
}
