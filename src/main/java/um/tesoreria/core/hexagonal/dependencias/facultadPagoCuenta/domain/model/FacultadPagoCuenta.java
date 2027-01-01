package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FacultadPagoCuenta {

    private Long facultadPagoCuentaId;
    private Integer facultadId;
    private Integer tipoPagoId;
    private BigDecimal cuenta;
}
