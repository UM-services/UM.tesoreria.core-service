/**
 * 
 */
package um.tesoreria.core.hexagonal.ubicacionArticulo.infrastructure.persistence.entity;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.*;
import um.tesoreria.core.model.Auditable;

/**
 * @author daniel
 *
 */
@Getter
@Setter
@Entity
@Table(name = "ubicacion_articulo", uniqueConstraints = { @UniqueConstraint(columnNames = { "ubicacionId", "articuloId" }) })
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionArticuloEntity extends Auditable implements Serializable {

	@Serial
    private static final long serialVersionUID = -8633226884908426808L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long ubicacionArticuloId;

	private Integer ubicacionId;
	private Long articuloId;
	
	@Column(name = "cuenta_contable")
	private BigDecimal numeroCuenta;

}
