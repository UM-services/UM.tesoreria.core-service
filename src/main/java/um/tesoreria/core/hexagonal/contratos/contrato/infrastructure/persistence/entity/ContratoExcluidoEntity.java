package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity;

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

@Getter
@Setter
@Entity
@Table(name = "vw_contrato_excluido")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContratoExcluidoEntity {
    @Id
    private String personakey;
    private BigDecimal personaId;
    private Integer documentoId;
    private String apellidonombre;
    private BigDecimal total;
}
