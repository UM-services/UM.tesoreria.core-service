package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import org.springframework.data.annotation.Immutable;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "vw_contratado_persona")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
public class ContratadoPersonaEntity {

    @Id
    private String uniqueId;
    private BigDecimal personaId;
    private Integer documentoId;
    private String apellido;
    private String nombre;
    private String cuit;

}
