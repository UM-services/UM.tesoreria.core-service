package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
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
@Table(name = "vw_cuentamensual")
@Immutable
@IdClass(CuentaMensualEntityId.class)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaMensualEntity {

    @Id
    private BigDecimal cuenta;
    @Id
    private Integer anho;
    @Id
    private Integer mes;
    private String nombre;
    private BigDecimal debe;
    private BigDecimal haber;
}
