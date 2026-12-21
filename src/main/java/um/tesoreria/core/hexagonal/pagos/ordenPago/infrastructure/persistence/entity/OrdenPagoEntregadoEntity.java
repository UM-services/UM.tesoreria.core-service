package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "vw_orden_pago_entregado")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenPagoEntregadoEntity {
    @Id
    private Long ordenPagoId;
    private BigDecimal entregado;
}
