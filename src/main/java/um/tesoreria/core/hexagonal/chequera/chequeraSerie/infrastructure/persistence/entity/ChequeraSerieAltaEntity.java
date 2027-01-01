package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter @Setter @Entity
@Table(name = "vw_chequera_alta", uniqueConstraints = {@UniqueConstraint(columnNames = {"chs_fac_id", "chs_tch_id", "chs_id"})})
@Immutable @Builder @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode(callSuper = false)
public class ChequeraSerieAltaEntity extends Auditable {
    @Id @Column(name = "clave") private Long chequeraId;
    @Column(name = "chs_fac_id") private Integer facultadId;
    @Column(name = "chs_tch_id") private Integer tipoChequeraId;
    @Column(name = "chs_id") private Long chequeraSerieId;
    @Column(name = "chs_per_id") private BigDecimal personaId;
    @Column(name = "chs_doc_id") private Integer documentoId;
    @Column(name = "chs_lec_id") private Integer lectivoId;
    @Column(name = "chs_art_id") private Integer arancelTipoId;
    @Column(name = "chs_cur_id") private Integer cursoId;
    @Column(name = "chs_asentado") private Integer asentado;
    @Column(name = "chs_geo_id") private Integer geograficaId;
    @Column(name = "chs_fecha") private OffsetDateTime fecha;
    @Column(name = "chs_cuotasp") private Integer cuotasPagadas;
    @Column(name = "chs_observ") private String observaciones;
    @Column(name = "chs_alt_id") private Integer alternativaId;
    @Column(name = "chs_algopagado") private Byte algoPagado;
    @Column(name = "chs_tim_id") private Integer tipoImpresionId;
    @Column(name = "flag_paypertic") private Byte flagPayperTic;
    private String usuarioId;
    private Byte enviado;
}
