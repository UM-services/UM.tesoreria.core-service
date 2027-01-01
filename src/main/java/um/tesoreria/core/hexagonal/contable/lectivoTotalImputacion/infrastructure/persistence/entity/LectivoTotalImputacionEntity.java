package um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.persistence.entity;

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
@Table(name = "lectivo_total_imputacion", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"facultadId", "lectivoId", "tipoChequeraId", "productoId"})})
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LectivoTotalImputacionEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long lectivoTotalImputacionId;

    private Integer facultadId;
    private Integer lectivoId;
    private Integer tipoChequeraId;
    private Integer productoId;

    @Column(name = "cuenta")
    private BigDecimal numeroCuenta;
}
