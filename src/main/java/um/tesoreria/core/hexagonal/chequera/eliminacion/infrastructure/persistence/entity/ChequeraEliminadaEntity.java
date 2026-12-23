package um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Entity
@Table(name = "chequera_eliminada", uniqueConstraints = {@UniqueConstraint(columnNames = {"facultadId", "tipoChequeraId", "chequeraSerieId"})})
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ChequeraEliminadaEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long chequeraEliminadaId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer arancelTipoId;
    private Integer cursoId;
    private byte asentado = 0;
    private Integer geograficaId;
    private OffsetDateTime fecha;
    private int cuotasPagadas = 0;
    private String observaciones = "";
    private Integer alternativaId;
    private byte algoPagado = 0;
    private Integer tipoImpresionId;
    private String usuarioId;

}
