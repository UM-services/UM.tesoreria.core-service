package um.tesoreria.core.hexagonal.sistema.tipoImpresion.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tipoimpresion")
public class TipoImpresionEntity {

    @Id
    @Column(name = "tim_id")
    private Integer tipoImpresionId;

    @Column(name = "tim_nombre")
    private String nombre;

}
