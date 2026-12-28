package um.tesoreria.core.hexagonal.dependencias.ubicacion.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.model.Auditable;

@Getter
@Setter
@Entity
@Table(name = "ubicacion")
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionEntity extends Auditable {

    @Id
    private Integer ubicacionId;

    private String nombre;
    private Integer dependenciaId;


}
