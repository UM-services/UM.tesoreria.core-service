package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "vw_cuenta_movimiento_asiento")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaMovimientoAsientoEntity extends Auditable {

    @Id
    private Long cuentaMovimientoId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime fechaContable;

    private Integer ordenContable;
    private String asiento;
    private Integer item;
    private BigDecimal numeroCuenta;
    @Builder.Default
    private Byte debita = 0;
    private Integer comprobanteId;
    private String concepto;
    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;
    private Integer proveedorId;
    @Builder.Default
    private Integer numeroAnulado = 0;
    @Builder.Default
    private Integer version = 0;
    private Long proveedorMovimientoId;
    private Long proveedorMovimientoIdOrdenPago;
    @Builder.Default
    private Byte apertura = 0;
}
