package um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngresoAsiento {

    private Long ingresoAsientoId;
    private Integer tipoPagoId;
    private OffsetDateTime fechaContable;
    private Integer ordenContable;
    private LocalDateTime created;
    private LocalDateTime updated;

    public IngresoAsiento(Long ingresoAsientoId, Integer tipoPagoId, OffsetDateTime fechaContable,
                          Integer ordenContable) {
        this.ingresoAsientoId = ingresoAsientoId;
        this.tipoPagoId = tipoPagoId;
        this.fechaContable = fechaContable;
        this.ordenContable = ordenContable;
    }

}
