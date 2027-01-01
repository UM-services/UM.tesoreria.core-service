package um.tesoreria.core.hexagonal.chequera.impresion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.SaveAllChequeraImpresionDetalleUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionDetalleRepository;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SaveAllChequeraImpresionDetalleUseCaseImpl implements SaveAllChequeraImpresionDetalleUseCase {
    private final ChequeraImpresionDetalleRepository repository;

    @Override
    public List<ChequeraImpresionDetalle> saveAllChequeraImpresionDetalle(List<ChequeraImpresionDetalle> detalles) {
        return repository.saveAll(detalles);
    }
}
