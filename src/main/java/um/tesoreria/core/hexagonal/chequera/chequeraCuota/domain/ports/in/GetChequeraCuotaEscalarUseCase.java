package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;

import java.util.List;
import java.util.Optional;

/**
 * Lectura liviana de cuotas con sólo sus campos escalares (sin enriquecer asociaciones
 * de facultad, tipo, producto ni serie), para consumidores que arman su propia vista.
 */
public interface GetChequeraCuotaEscalarUseCase {

    Optional<ChequeraCuota> getById(Long chequeraCuotaId);

    List<ChequeraCuota> getByIds(List<Long> chequeraCuotaIds);

}
