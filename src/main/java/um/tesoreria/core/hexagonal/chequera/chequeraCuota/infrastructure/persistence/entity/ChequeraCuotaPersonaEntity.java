package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity;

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
@Table(name = "vw_chequera_cuota_persona")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChequeraCuotaPersonaEntity extends Auditable {
    @Id
    @Column(name = "chc_id")
    private Long chequeraCuotaId;
    @Column(name = "persona_id")
    private BigDecimal personaId;
    @Column(name = "documento_id")
    private Integer documentoId;
    @Column(name = "chc_fac_id")
    private Integer facultadId;
    @Column(name = "chc_tch_id")
    private Integer tipoChequeraId;
    @Column(name = "chc_chs_id")
    private Long chequeraSerieId;
    @Column(name = "chc_pro_id")
    private Integer productoId;
    @Column(name = "chc_alt_id")
    private Integer alternativaId;
    @Column(name = "chc_cuo_id")
    private Integer cuotaId;
    @Builder.Default
    @Column(name = "chc_mes")
    private Integer mes = 0;
    @Builder.Default
    @Column(name = "chc_anio")
    private Integer anho = 0;
    @Column(name = "chc_1er_vencimiento")
    private OffsetDateTime vencimiento1;
    @Builder.Default
    @Column(name = "chc_1er_importe")
    private BigDecimal importe1 = BigDecimal.ZERO;
    @Builder.Default
    @Column(name = "importe1_original")
    private BigDecimal importe1Original = BigDecimal.ZERO;
    @Column(name = "chc_2do_vencimiento")
    private OffsetDateTime vencimiento2;
    @Builder.Default
    @Column(name = "chc_2do_importe")
    private BigDecimal importe2 = BigDecimal.ZERO;
    @Column(name = "importe2_original")
    private BigDecimal importe2Original;
    @Column(name = "chc_3er_vencimiento")
    private OffsetDateTime vencimiento3;
    @Builder.Default
    @Column(name = "chc_3er_importe")
    private BigDecimal importe3 = BigDecimal.ZERO;
    @Builder.Default
    @Column(name = "importe3_original")
    private BigDecimal importe3Original = BigDecimal.ZERO;
    @Builder.Default
    @Column(name = "chc_codigo_barras")
    private String codigoBarras = "";
    @Builder.Default
    @Column(name = "chc_i2of5")
    private String i2Of5 = "";
    @Builder.Default
    @Column(name = "chc_pagado")
    private Byte pagado = 0;
    @Builder.Default
    @Column(name = "chc_baja")
    private Byte baja = 0;
    @Builder.Default
    @Column(name = "chc_manual")
    private Byte manual = 0;
    @Builder.Default
    @Column(name = "chc_tra_id")
    private Integer tramoId = 0;
}
