package um.tesoreria.core.hexagonal.chequera.baja.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Baja {

    private Long bajaId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Long chequeraId;
    private Integer lectivoId;
    private BigDecimal personaId;
    private Integer documentoId;
    private OffsetDateTime fecha;
    private String observaciones;
    private Byte egresado;
    private LocalDateTime created;
    private LocalDateTime updated;

}
