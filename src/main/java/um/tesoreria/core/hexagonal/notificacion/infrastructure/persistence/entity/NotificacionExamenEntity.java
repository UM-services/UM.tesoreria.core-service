package um.tesoreria.core.hexagonal.notificacion.infrastructure.persistence.entity;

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

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "notificacion_examen")
public class NotificacionExamenEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notificacion_examen_id")
    private Long notificacionexamenId;

    @Column(name = "facultad_id")
    private Integer facultadId;

    @Column(name = "geografica_id")
    private Integer geograficaId;

    @Column(name = "e_mail")
    private String email;

}
