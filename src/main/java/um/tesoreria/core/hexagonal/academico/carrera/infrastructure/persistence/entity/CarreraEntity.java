package um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;


@Data
@Entity
@Table(name = "carrera", uniqueConstraints = {@UniqueConstraint(columnNames = {"car_fac_id", "car_pla_id", "car_id"})})
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CarreraEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "clave")
    private Long uniqueId;

    @Column(name = "car_fac_id")
    private Integer facultadId;

    @Column(name = "car_pla_id")
    private Integer planId;

    @Column(name = "car_id")
    private Integer carreraId;

    @Column(name = "car_nombre")
    private String nombre = "";

    @Column(name = "car_iniciales")
    private String iniciales = "";

    @Column(name = "car_titulo")
    private String titulo = "";

    @Column(name = "trabajo_final")
    private byte trabajofinal = 0;

    private String resolucion = "";

    @Column(name = "car_chequnica")
    private byte chequeraunica = 0;

    private Integer bloqueId;
    private int obligatorias = 0;
    private int optativas = 0;
    private byte vigente = 0;
}
