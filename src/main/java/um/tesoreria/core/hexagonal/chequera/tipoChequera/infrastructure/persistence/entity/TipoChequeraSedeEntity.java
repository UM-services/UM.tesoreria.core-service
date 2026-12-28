package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

@Getter
@Setter
@Entity
@Table(name = "vw_tipochequera_sede")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoChequeraSedeEntity {
    @Id
    private Integer tipoChequeraId;
    private String nombre;
    private Integer geograficaId;
    private String sede;
    private Integer claseChequeraId;
}
