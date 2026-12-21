package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Valor de una orden de pago con los datos de presentación propios de este slice.
 * Los ids se conservan y la descripción del tipo de valor y de la cuenta bancaria se
 * resuelve por los puertos públicos de pagos y contable.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValorAplicado {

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
    private String concepto;
    private String banco;
    private String numeroBancaria;
}
