package um.tesoreria.core.hexagonal.chequera.impresion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.TouchChequeraImpresionCabeceraUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionCabeceraRepository;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class TouchChequeraImpresionCabeceraUseCaseImpl implements TouchChequeraImpresionCabeceraUseCase {
    private final ChequeraImpresionCabeceraRepository repository;

    @Override
    public ChequeraImpresionCabecera touchChequeraImpresionCabecera(ChequeraImpresionCabecera cabecera, OffsetDateTime fecha) {
        cabecera.setFecha(fecha);
        return repository.save(cabecera);
    }
}
