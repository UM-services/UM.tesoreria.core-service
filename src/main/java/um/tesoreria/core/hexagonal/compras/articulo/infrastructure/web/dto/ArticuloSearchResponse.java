package um.tesoreria.core.hexagonal.compras.articulo.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import um.tesoreria.core.hexagonal.compras.articulo.domain.model.ArticuloCuenta;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticuloSearchResponse {
    private Long articuloId;
    private String nombre;
    private String descripcion;
    private String unidad;
    private BigDecimal precio;
    private Byte inventariable;
    private Long stockMinimo;
    private BigDecimal numeroCuenta;
    private ArticuloCuenta cuenta;
    private String tipo;
    private Byte directo;
    private Byte habilitado;
    private String search;
    private OffsetDateTime fechaAuditoria;
    private String usuarioAuditoria;
}
