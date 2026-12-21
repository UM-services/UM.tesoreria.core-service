package um.tesoreria.core.hexagonal.chequera.impresion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.GetAllChequeraImpresionDetalleByCabeceraIdsUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionDetalleRepository;
import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllChequeraImpresionDetalleByCabeceraIdsUseCaseImpl implements GetAllChequeraImpresionDetalleByCabeceraIdsUseCase {
    private final ChequeraImpresionDetalleRepository repository;

    @Override
    public List<ChequeraImpresionDetalle> getAllChequeraImpresionDetalleByCabeceraIds(Collection<Long> chequeraImpresionCabeceraIds) {
        return repository.findAllByChequeraImpresionCabeceraIdIn(chequeraImpresionCabeceraIds);
    }
}
