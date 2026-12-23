package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter @Setter @Entity
@Table(name = "chequera_cuota_reemplazo", uniqueConstraints = {@UniqueConstraint(columnNames = {"ccr_fac_id", "ccr_tch_id", "ccr_chs_id", "ccr_pro_id", "ccr_alt_id", "ccr_cuo_id"})})
@EqualsAndHashCode(callSuper = false)
@Builder @NoArgsConstructor @AllArgsConstructor
public class ChequeraCuotaReemplazoEntity extends Auditable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "clave")
    private Long chequeraCuotaReemplazoId;
    @Column(name = "ccr_fac_id") private Integer facultadId;
    @Column(name = "ccr_tch_id") private Integer tipoChequeraId;
    @Column(name = "ccr_chs_id") private Long chequeraSerieId;
    @Column(name = "ccr_pro_id") private Integer productoId;
    @Column(name = "ccr_alt_id") private Integer alternativaId;
    @Column(name = "ccr_cuo_id") private Integer cuotaId;
    @Builder.Default @Column(name = "ccr_mes") private int mes = 0;
    @Builder.Default @Column(name = "ccr_anio") private int anho = 0;
    @Column(name = "arancel_tipo_id") private Integer arancelTipoId;
    @Column(name = "ccr_1er_Vencimiento") private OffsetDateTime vencimiento1;
    @Builder.Default @Column(name = "ccr_1er_Importe") private BigDecimal importe1 = BigDecimal.ZERO;
    @Builder.Default @Column(name = "importe1_original") private BigDecimal importe1Original = BigDecimal.ZERO;
    @Column(name = "ccr_2do_Vencimiento") private OffsetDateTime vencimiento2;
    @Builder.Default @Column(name = "ccr_2do_Importe") private BigDecimal importe2 = BigDecimal.ZERO;
    @Builder.Default @Column(name = "importe2_original") private BigDecimal importe2Original = BigDecimal.ZERO;
    @Column(name = "ccr_3er_Vencimiento") private OffsetDateTime vencimiento3;
    @Builder.Default @Column(name = "ccr_3er_Importe") private BigDecimal importe3 = BigDecimal.ZERO;
    @Builder.Default @Column(name = "importe3_original") private BigDecimal importe3Original = BigDecimal.ZERO;
    @Builder.Default @Column(name = "ccr_Codigo_Barras") private String codigoBarras = "";
    @Builder.Default @Column(name = "ccr_I2of5") private String i2Of5 = "";
    @Builder.Default @Column(name = "ccr_Pagado") private byte pagado = 0;
    @Builder.Default @Column(name = "ccr_Baja") private byte baja = 0;
    @Builder.Default @Column(name = "ccr_Manual") private byte manual = 0;
    @Column(name = "ccr_Tra_ID") private Integer tramoId;
    @Builder.Default private byte compensada = 0;
}
