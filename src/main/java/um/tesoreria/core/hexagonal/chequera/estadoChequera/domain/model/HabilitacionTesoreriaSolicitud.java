package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HabilitacionTesoreriaSolicitud {

    private Integer facultadId;
    private BigDecimal personaId;
    private Integer documentoId;
    private BigDecimal deuda;
    private Byte manual;
    private String observaciones;
    private OffsetDateTime fechaTope;
}
