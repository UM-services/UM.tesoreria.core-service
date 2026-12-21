package um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraMessageCheck {

    private UUID chequeraMessageCheckId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private String payload;
    private LocalDateTime created;
    private LocalDateTime updated;

}
