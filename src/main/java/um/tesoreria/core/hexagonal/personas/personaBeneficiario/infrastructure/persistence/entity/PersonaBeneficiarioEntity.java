package um.tesoreria.core.hexagonal.personas.personaBeneficiario.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
@Table(name = "persona_beneficiario")
public class PersonaBeneficiarioEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "persona_beneficiario_id")
    private Long personaBeneficiarioId;

    @Column(name = "persona_unique_id")
    private Long personaUniqueId;

    @Column(name = "documento")
    private BigDecimal documento;

    @Column(name = "apellido_nombre")
    @Builder.Default
    private String apellidoNombre = "";

    @Column(name = "cuit")
    private String cuit;

    @Column(name = "cbu")
    private String cbu;

}
