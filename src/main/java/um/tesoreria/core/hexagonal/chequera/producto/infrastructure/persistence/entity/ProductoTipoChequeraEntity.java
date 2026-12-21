package um.tesoreria.core.hexagonal.chequera.producto.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import um.tesoreria.core.model.Auditable;

import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = "vw_producto_tipochequera")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoTipoChequeraEntity extends Auditable implements Serializable {

    private static final long serialVersionUID = -6310318043044921867L;

    @Id
    @Column(name = "lectivototal_id")
    private Long lectivototalId;

    @Column(name = "pro_id")
    private Integer productoId;

    @Column(name = "pro_nombre")
    private String nombre;

    @Column(name = "facultad_id")
    private Integer facultadId;

    @Column(name = "lectivo_id")
    private Integer lectivoId;

    @Column(name = "tipochequera_id")
    private Integer tipochequeraId;

}
