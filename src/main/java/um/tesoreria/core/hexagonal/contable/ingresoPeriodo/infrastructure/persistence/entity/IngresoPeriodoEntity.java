package um.tesoreria.core.hexagonal.contable.ingresoPeriodo.infrastructure.persistence.entity;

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
@Table(name = "vw_ingreso_periodo")
@IdClass(IngresoPeriodoEntityId.class)
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IngresoPeriodoEntity {
    @Id
    private Integer facultadId;
    @Id
    private Integer geograficaId;
    @Id
    private Integer tipopagoId;
    @Id
    private Integer mes;
    @Id
    private Integer anho;
    private Integer cantidad;
    private BigDecimal total;
}
