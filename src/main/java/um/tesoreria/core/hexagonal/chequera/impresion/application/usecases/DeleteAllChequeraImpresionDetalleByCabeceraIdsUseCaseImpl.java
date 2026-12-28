package um.tesoreria.core.hexagonal.chequera.impresion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.DeleteAllChequeraImpresionDetalleByCabeceraIdsUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionDetalleRepository;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import java.util.Collection;

@Component
@RequiredArgsConstructor
public class DeleteAllChequeraImpresionDetalleByCabeceraIdsUseCaseImpl implements DeleteAllChequeraImpresionDetalleByCabeceraIdsUseCase {
    private final ChequeraImpresionDetalleRepository repository;

    @Override
    public void deleteAllChequeraImpresionDetalleByCabeceraIds(Collection<Long> chequeraImpresionCabeceraIds) {
        if (chequeraImpresionCabeceraIds == null || chequeraImpresionCabeceraIds.isEmpty()) {
            return;
        }
        repository.deleteAllByChequeraImpresionCabeceraIdIn(chequeraImpresionCabeceraIds);
    }
}
