package um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "vw_legajo_key")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LegajoKeyEntity extends Auditable {

    @Id
    private String unified;

    @Column(name = "ale_id")
    private Long legajoId;

    @Column(name = "ale_per_id")
    private BigDecimal personaId;

    @Column(name = "ale_doc_id")
    private Integer documentoId;

    @Column(name = "ale_fac_id")
    private Integer facultadId;

    @Column(name = "ale_leg_id")
    private Long numerolegajo;

    @Column(name = "ale_fecha")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime fecha;

    @Column(name = "ale_lec_id")
    private Integer lectivoId;

    @Column(name = "ale_pla_id")
    private Integer planId;

    @Column(name = "ale_car_id")
    private Integer carreraId;

    @Column(name = "ale_carrera")
    private Byte tienecarrera;

    @Column(name = "ale_geo_id")
    private Integer geograficaId;

    @Column(name = "ale_contrasenia")
    private String contrasenha;

    private Byte intercambio;
}
