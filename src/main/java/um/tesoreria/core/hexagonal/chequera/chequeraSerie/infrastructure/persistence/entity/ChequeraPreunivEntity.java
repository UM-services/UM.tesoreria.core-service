package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "vw_chequera_preuniv")
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChequeraPreunivEntity {
    @Id
    private Long chequeraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer lectivoId;
    private Integer geograficaId;
    private Integer arancelTipoId;
    private BigDecimal personaId;
    private Integer documentoId;
    private String personaKey;
}
