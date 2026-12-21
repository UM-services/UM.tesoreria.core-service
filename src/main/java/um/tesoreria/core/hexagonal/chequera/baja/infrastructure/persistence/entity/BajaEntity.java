package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "baja", uniqueConstraints = {@UniqueConstraint(columnNames = {"baj_fac_id", "baj_tch_id", "baj_chs_id"})})
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BajaEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bajaId;

    @Column(name = "baj_fac_id")
    private Integer facultadId;

    @Column(name = "baj_tch_id")
    private Integer tipoChequeraId;

    @Column(name = "baj_chs_id")
    private Long chequeraSerieId;

    private Long chequeraId;

    @Column(name = "baj_lec_id")
    private Integer lectivoId;

    @Column(name = "baj_per_id")
    private BigDecimal personaId;

    @Column(name = "baj_doc_id")
    private Integer documentoId;

    @Column(name = "baj_fecha")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime fecha;

    @Column(name = "baj_observaciones")
    private String observaciones;

    @Builder.Default
    private Byte egresado = 0;

}
