package um.tesoreria.core.hexagonal.track.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

@Getter
@Setter
@Entity
@Table(name = "track")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long trackId;

    @Builder.Default
    private String descripcion = "";

}
