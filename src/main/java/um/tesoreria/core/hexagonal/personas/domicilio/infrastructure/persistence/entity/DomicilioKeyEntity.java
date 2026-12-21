package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.persistence.entity;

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
@Table(name = "vw_domicilio_key")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DomicilioKeyEntity extends Auditable {

    @Id
    private String unified;

    @Column(name = "dom_id")
    private Long domicilioId;

    @Column(name = "dom_per_id")
    private BigDecimal personaId;

    @Column(name = "dom_doc_id")
    private Integer documentoId;

    @Column(name = "dom_fecha")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    @Builder.Default
    private OffsetDateTime fecha = OffsetDateTime.now();

    @Column(name = "dom_calle")
    private String calle;

    @Column(name = "dom_puerta")
    private String puerta;

    @Column(name = "dom_piso")
    private String piso;

    @Column(name = "dom_dpto")
    private String dpto;

    @Column(name = "dom_telefono")
    private String telefono;

    @Column(name = "dom_movil")
    private String movil;

    @Column(name = "dom_observ")
    private String observaciones;

    @Column(name = "dom_codpostal")
    private String codigoPostal;

    @Column(name = "dom_fac_id")
    private Integer facultadId;

    @Column(name = "dom_prv_id")
    private Integer provinciaId;

    @Column(name = "dom_loc_id")
    private Integer localidadId;

    @Column(name = "dom_e_mail")
    private String emailPersonal;

    @Column(name = "mail_institucional")
    private String emailInstitucional;

    @Column(name = "dom_laboral")
    private String laboral;
}
