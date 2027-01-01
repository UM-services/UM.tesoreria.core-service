package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReciboMessageCheck {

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
    private LocalDateTime created;
    private LocalDateTime updated;

}
