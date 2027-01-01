package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import um.tesoreria.core.model.Auditable;

import java.util.UUID;

@Data
@Entity
@Table(name = "chequera_message_check")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ChequeraMessageCheckEntity extends Auditable {

    @Id
    private UUID chequeraMessageCheckId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private String payload;

}
