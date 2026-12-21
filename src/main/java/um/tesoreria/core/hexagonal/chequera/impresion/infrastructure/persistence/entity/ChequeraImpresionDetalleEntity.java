package um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Entity
@Table(name = "chequera_d_impresion")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ChequeraImpresionDetalleEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long chequeraImpresionDetalleId;

    private Long chequeraImpresionCabeceraId;
    private Integer facultadId;

    @Column(name = "tipochequera_id")
    private Integer tipoChequeraId;

    @Column(name = "chequeraserie_id")
    private Long chequeraSerieId;

    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private String titulo = "";
    private BigDecimal total = BigDecimal.ZERO;
    private int cuotas = 0;
    private int mes = 0;
    private int anho = 0;
    private Integer arancelTipoId;

    @Column(name = "vencimiento_1")
    private OffsetDateTime vencimiento1;

    @Column(name = "importe_1")
    private BigDecimal importe1 = BigDecimal.ZERO;

    @Column(name = "vencimiento_2")
    private OffsetDateTime vencimiento2;

    @Column(name = "importe_2")
    private BigDecimal importe2 = BigDecimal.ZERO;

    @Column(name = "vencimiento_3")
    private OffsetDateTime vencimiento3;

    @Column(name = "importe_3")
    private BigDecimal importe3 = BigDecimal.ZERO;

    private String usuarioId;
    private Long version;
}
