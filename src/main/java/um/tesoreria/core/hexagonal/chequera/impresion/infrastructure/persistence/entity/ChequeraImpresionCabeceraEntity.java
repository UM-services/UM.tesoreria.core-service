package um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Entity
@Table(name = "chequera_c_impresion")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ChequeraImpresionCabeceraEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long chequeraImpresionCabeceraId;

    private Integer facultadId;

    @Column(name = "tipochequera_id")
    private Integer tipoChequeraId;

    @Column(name = "chequeraserie_id")
    private Long chequeraSerieId;

    private OffsetDateTime fecha;

    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer geograficaId;

    @Column(name = "aranceltipo_id")
    private Integer arancelTipoId;

    private Integer alternativaId;
    private String usuarioId;
    private Long version;
    private byte hpum = 0;
    private BigDecimal becaPorcentaje = BigDecimal.ZERO;
    private String becaResolucion;
    private OffsetDateTime becaFecha;
    private Long becaUserId;
}
