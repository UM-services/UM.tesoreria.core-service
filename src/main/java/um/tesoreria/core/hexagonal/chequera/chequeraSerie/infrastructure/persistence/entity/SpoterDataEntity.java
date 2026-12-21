package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;

@Getter @Setter @Entity
@Table(name = "spoter_data")
@Builder @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode(callSuper = false)
public class SpoterDataEntity extends Auditable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long spoterDataId;
    private BigDecimal personaId;
    private Integer documentoId;
    @Builder.Default private String apellido = "";
    @Builder.Default private String nombre = "";
    private Integer facultadId;
    private Integer geograficaId;
    private Integer lectivoId;
    private Integer planId;
    private Integer carreraId;
    @Builder.Default private String emailPersonal = "";
    @Builder.Default private String celular = "";
    @Builder.Default private byte status = 0;
    @Builder.Default private String message = "";
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer alternativaId;
}
