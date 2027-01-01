package um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.ports.in;

import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.model.TesoreriaEstadoFacultad;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface SaveTesoreriaEstadoUseCase {

    TesoreriaEstadoFacultad save(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                 BigDecimal deuda, Byte manual, String observaciones, OffsetDateTime fechaTope);
}
