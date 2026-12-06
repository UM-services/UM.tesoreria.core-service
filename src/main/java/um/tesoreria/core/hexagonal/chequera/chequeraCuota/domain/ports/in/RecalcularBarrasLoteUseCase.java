package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.RecalcularBarrasLoteResultado;

import java.util.List;

public interface RecalcularBarrasLoteUseCase {

    RecalcularBarrasLoteResultado recalcular(List<Long> chequeraCuotaIds);

}
