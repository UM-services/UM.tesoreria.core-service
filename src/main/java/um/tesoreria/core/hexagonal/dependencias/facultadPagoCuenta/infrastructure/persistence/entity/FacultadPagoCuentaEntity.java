package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import um.tesoreria.core.model.Auditable;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "facultad_pago_cuenta", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"facultad_id", "tipo_pago_id"})})
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
public class FacultadPagoCuentaEntity extends Auditable implements Serializable {

    private static final long serialVersionUID = 145988456099718397L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long facultadPagoCuentaId;

    private Integer facultadId;
    private Integer tipoPagoId;
    private BigDecimal cuenta;
}
