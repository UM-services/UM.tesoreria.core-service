package um.tesoreria.core.hexagonal.personas.postal.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.model.Auditable;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "postal")
public class PostalEntity extends Auditable {

    @Id
    @Column(name = "pos_codigo")
    private Integer codigopostal;

    @Column(name = "pos_distrito")
    @Builder.Default
    private String distrito = "";

    @Column(name = "pos_localidad")
    @Builder.Default
    private String localidad = "";

    @Column(name = "pos_provincia")
    @Builder.Default
    private String provincia = "";

}
