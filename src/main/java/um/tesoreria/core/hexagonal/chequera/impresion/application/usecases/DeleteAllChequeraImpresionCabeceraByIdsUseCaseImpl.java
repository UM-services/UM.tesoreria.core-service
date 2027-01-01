package um.tesoreria.core.hexagonal.chequera.impresion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.DeleteAllChequeraImpresionCabeceraByIdsUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionCabeceraRepository;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DeleteAllChequeraImpresionCabeceraByIdsUseCaseImpl implements DeleteAllChequeraImpresionCabeceraByIdsUseCase {
    private final ChequeraImpresionCabeceraRepository repository;

    @Override
    public void deleteAllChequeraImpresionCabeceraByIds(List<Long> chequeraImpresionCabeceraIds) {
        if (chequeraImpresionCabeceraIds == null || chequeraImpresionCabeceraIds.isEmpty()) {
            return;
        }
        repository.deleteAllByChequeraImpresionCabeceraIdIn(chequeraImpresionCabeceraIds);
    }
}
