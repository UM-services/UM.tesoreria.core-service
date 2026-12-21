package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.persistence.entity;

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

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "coeficiente_inflacion", uniqueConstraints = {@UniqueConstraint(columnNames = {"anho", "mes"})})
public class CoeficienteInflacionEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "coeficienteinflacion_id")
    private Long coeficienteinflacionId;

    @Column(name = "anho")
    private Integer anho;

    @Column(name = "mes")
    private Integer mes;

    @Column(name = "coeficiente")
    private BigDecimal coeficiente;

}
