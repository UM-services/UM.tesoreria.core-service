package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.model.Auditable;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "ingreso_asiento", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"ina_fecha", "ina_tpa_id"})
})
public class IngresoAsientoEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ina_id")
    private Long ingresoAsientoId;

    @Column(name = "ina_tpa_id")
    private Integer tipoPagoId;

    @Column(name = "ina_fecha")
    private OffsetDateTime fechaContable;

    @Column(name = "ina_nrocomp")
    private Integer ordenContable;

}
