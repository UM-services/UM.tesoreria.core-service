package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter @Setter @Entity
@Table(name = "chequera_pago_reemplazo", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"cpr_fac_id", "cpr_tch_id", "cpr_chs_id", "cpr_pro_id", "cpr_alt_id", "cpr_cuo_id", "cpr_orden"})})
@EqualsAndHashCode(callSuper = false)
@Builder @NoArgsConstructor @AllArgsConstructor
public class ChequeraPagoReemplazoEntity extends Auditable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "clave")
    private Long chequeraPagoReemplazoId;
    @Column(name = "cpr_fac_id") private Integer facultadId;
    @Column(name = "cpr_tch_id") private Integer tipoChequeraId;
    @Column(name = "cpr_chs_id") private Long chequeraSerieId;
    @Column(name = "cpr_pro_id") private Integer productoId;
    @Column(name = "cpr_alt_id") private Integer alternativaId;
    @Column(name = "cpr_cuo_id") private Integer cuotaId;
    @Builder.Default @Column(name = "cpr_orden") private Integer orden = 0;
    @Builder.Default @Column(name = "cpr_mes") private Integer mes = 0;
    @Builder.Default @Column(name = "cpr_anio") private Integer anho = 0;
    @Column(name = "cpr_fecha") private OffsetDateTime fecha;
    @Column(name = "cpr_acred") private OffsetDateTime acreditacion;
    @Builder.Default @Column(name = "cpr_importe") private BigDecimal importe = BigDecimal.ZERO;
    @Builder.Default @Column(name = "cpr_path") private String path = "";
    @Builder.Default @Column(name = "cpr_archivo") private String archivo = "";
    @Builder.Default @Column(name = "cpr_observaciones") private String observaciones = "";
    @Column(name = "cpr_arb_id") private Long archivoBancoId;
    @Column(name = "cpr_arb_id_acred") private Long archivoBancoIdAcreditacion;
    @Builder.Default private Integer verificador = 0;
    @Column(name = "cpr_tpa_id") private Integer tipoPagoId;
}
