package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.CuotaPeriodo;
import java.util.List;

public interface FindAllPeriodosLectivoUseCase {
    List<CuotaPeriodo> findAllPeriodosLectivo(Integer lectivoId);
}
