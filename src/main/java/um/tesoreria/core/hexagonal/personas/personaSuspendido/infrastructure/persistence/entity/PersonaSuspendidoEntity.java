package um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "persona_suspendido", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"persona_id", "documento_id"})
})
public class PersonaSuspendidoEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "persona_suspendido_id")
    private Long personaSuspendidoId;

    @Column(name = "persona_id")
    private BigDecimal personaId;

    @Column(name = "documento_id")
    private Integer documentoId;

    @Column(name = "facultad_id")
    private Integer facultadId;

    @Column(name = "geografica_id")
    private Integer geograficaId;

    @Column(name = "notificado")
    private Byte notificado;

}
