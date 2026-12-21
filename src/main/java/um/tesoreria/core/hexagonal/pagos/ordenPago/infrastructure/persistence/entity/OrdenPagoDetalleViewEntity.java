package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.springframework.data.annotation.Immutable;

@Data
@Entity
@Table(name = "vw_orden_pago_detalle")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
public class OrdenPagoDetalleViewEntity {

    @Id
    private String id = "";
    private String ordenPagoDetalle = "";

}
