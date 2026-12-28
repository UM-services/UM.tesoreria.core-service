package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "vw_cuenta_search")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaSearchEntity {

    @Id
    private BigDecimal numeroCuenta;
    private String nombre;
    private Byte integradora;
    private Integer grado;
    private BigDecimal grado1;
    private BigDecimal grado2;
    private BigDecimal grado3;
    private BigDecimal grado4;
    private Integer geograficaId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime fechaBloqueo;
    private Long cuentaContableId;
    @Builder.Default
    private Byte visible = 0;
    private String search;
}
