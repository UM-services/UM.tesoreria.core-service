package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.entity;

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
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Immutable
@Table(name = "vw_cuota_deuda_ppt")
public class CuotaDeudaPayPerTicEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long chequeraCuotaId;

    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private Integer mes;
    private Integer anho;
    private OffsetDateTime vencimiento1;
    @Builder.Default
    private BigDecimal importe1 = BigDecimal.ZERO;
    @Column(name = "importe1_original")
    @Builder.Default
    private BigDecimal importe1Original = BigDecimal.ZERO;
    private OffsetDateTime vencimiento2;
    @Builder.Default
    private BigDecimal importe2 = BigDecimal.ZERO;
    @Column(name = "importe2_original")
    private BigDecimal importe2Original;
    private OffsetDateTime vencimiento3;
    @Builder.Default
    private BigDecimal importe3 = BigDecimal.ZERO;
    @Column(name = "importe3_original")
    @Builder.Default
    private BigDecimal importe3Original = BigDecimal.ZERO;
    private String codigoBarras;
    @Column(name = "i2_of5")
    private String i2Of5;
    private Byte pagado;
    private Byte baja;
    private Byte manual;
    private Integer tramoId;

}
