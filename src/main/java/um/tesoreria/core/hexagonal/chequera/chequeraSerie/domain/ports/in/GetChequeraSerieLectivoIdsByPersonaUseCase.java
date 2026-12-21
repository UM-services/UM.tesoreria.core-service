package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import java.math.BigDecimal;
import java.util.List;

public interface GetChequeraSerieLectivoIdsByPersonaUseCase {
    List<Integer> findAllLectivoIdsByPersona(BigDecimal personaId, Integer documentoId);
}
