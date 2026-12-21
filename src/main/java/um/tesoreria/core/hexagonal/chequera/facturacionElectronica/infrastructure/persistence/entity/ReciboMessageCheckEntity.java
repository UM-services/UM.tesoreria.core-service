package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;
import um.tesoreria.core.model.Auditable;

import java.util.UUID;

@Data
@Entity
@Table(name = "recibo_message_check")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ReciboMessageCheckEntity extends Auditable {

    @Id
    private UUID reciboMessageCheckId;
    private Long facturacionElectronicaId;
    private Long chequeraPagoId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;
    private String payload;

}
