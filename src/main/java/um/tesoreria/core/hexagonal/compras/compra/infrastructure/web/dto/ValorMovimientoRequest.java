package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto;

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
public class ValorMovimientoRequest {

    private Long valorMovimientoId;
    private Integer valorId;
    private OffsetDateTime fechaEmision;
    private Long numero;
    private Long bancariaIdOrigen;
    private OffsetDateTime fechaEfectivizacion;
    private BigDecimal importe;
    private String estado;
    private String nombreTitular;
    private String cuitTitular;
    private Long reemplazo;
    private OffsetDateTime fechaContable;
    private Integer ordenContable;
    private String letras;
    private OffsetDateTime fechaContableAnulacion;
    private Integer ordenContableAnulacion;
}
