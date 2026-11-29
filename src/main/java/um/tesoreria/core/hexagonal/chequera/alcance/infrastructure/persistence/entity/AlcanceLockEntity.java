package um.tesoreria.core.hexagonal.chequera.alcance.infrastructure.persistence.entity;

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
import org.hibernate.annotations.DynamicUpdate;
import um.tesoreria.core.model.Auditable;

@Getter
@Setter
@Entity
@DynamicUpdate
@Table(name = "chequera_alcance_lock")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlcanceLockEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "lock_id")
    private Long lockId;

    @Column(name = "lectivo_id", nullable = false)
    private Integer lectivoId;

    @Column(name = "facultad_id", nullable = false)
    private Integer facultadId;

    @Column(name = "geografica_id", nullable = false)
    private Integer geograficaId;

    @Column(name = "tipo", length = 20, nullable = false)
    private String tipo;

    @Column(name = "ref_id")
    private Long refId;

    @Column(name = "usuario_login", length = 50)
    private String usuarioLogin;
}
