package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter @Setter @Entity
@Table(name = "vw_chequera_serie_alta_full", uniqueConstraints = {@UniqueConstraint(columnNames = {"facultadId", "tipoChequeraId", "chequeraSerieId"})})
@Immutable @Builder @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode(callSuper = false)
public class ChequeraSerieAltaFullEntity extends Auditable {
    @Id private Long chequeraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer arancelTipoId;
    private Integer cursoId;
    private Integer asentado;
    private Integer geograficaId;
    private OffsetDateTime fecha;
    private Integer cuotasPagadas;
    private String observaciones;
    private Integer alternativaId;
    private Byte algoPagado;
    private Integer tipoImpresionId;
    private Byte flagPayperTic;
    private String usuarioId;
    private Byte enviado;
}
