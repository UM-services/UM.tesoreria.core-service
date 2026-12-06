package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception.ChequeraCuotaException;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.RecalcularBarrasLoteResultado;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.RecalcularBarrasLoteUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.RecalcularBarrasUseCase;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

/**
 * Recalcula el código de barras de un conjunto acotado de cuotas (las inconsistentes de un
 * período). Cada cuota se procesa de forma independiente: si una tiene datos incoherentes se omite
 * con su motivo y el resto continúa.
 */
@Component
@RequiredArgsConstructor
public class RecalcularBarrasLoteUseCaseImpl implements RecalcularBarrasLoteUseCase {

    /** Tope defensivo: el botón está pensado para las inconsistencias de un período, no para toda la base. */
    static final int MAX_LOTE = 2000;

    private final RecalcularBarrasUseCase recalcularBarrasUseCase;

    @Override
    public RecalcularBarrasLoteResultado recalcular(List<Long> chequeraCuotaIds) {
        List<Long> ids = chequeraCuotaIds == null ? List.of()
                : new ArrayList<>(new LinkedHashSet<>(chequeraCuotaIds.stream()
                .filter(Objects::nonNull).toList()));
        if (ids.size() > MAX_LOTE) {
            throw new IllegalArgumentException(
                    "El lote supera el máximo de " + MAX_LOTE + " cuotas");
        }
        List<RecalcularBarrasLoteResultado.Omitida> omitidas = new ArrayList<>();
        int recalculadas = 0;
        for (Long id : ids) {
            try {
                recalcularBarrasUseCase.recalcularBarras(id);
                recalculadas++;
            } catch (ChequeraCuotaException e) {
                omitidas.add(new RecalcularBarrasLoteResultado.Omitida(id, "No existe la cuota"));
            } catch (IllegalStateException e) {
                omitidas.add(new RecalcularBarrasLoteResultado.Omitida(id, e.getMessage()));
            }
        }
        return new RecalcularBarrasLoteResultado(ids.size(), recalculadas, omitidas);
    }

}
