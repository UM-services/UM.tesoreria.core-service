package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Immutable
@Table(name = "vw_tipo_pago_fecha_acreditacion")
public class TipoPagoFechaAcreditacionEntity {

    @Id
    private String uniqueId;
    private Integer tipoPagoId;
    private OffsetDateTime fechaAcreditacion;
}
