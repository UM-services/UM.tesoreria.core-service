package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HabilitacionTesoreriaEstado {

    private Long tesoreriaEstadoId;
    private Byte manual;
    private OffsetDateTime fechaTope;
    private String observaciones;
}
