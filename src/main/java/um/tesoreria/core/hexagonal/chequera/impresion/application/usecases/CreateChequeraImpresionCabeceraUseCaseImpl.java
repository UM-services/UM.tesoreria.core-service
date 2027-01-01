package um.tesoreria.core.hexagonal.chequera.impresion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.CreateChequeraImpresionCabeceraUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionCabeceraRepository;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;

@Component
@RequiredArgsConstructor
public class CreateChequeraImpresionCabeceraUseCaseImpl implements CreateChequeraImpresionCabeceraUseCase {
    private final ChequeraImpresionCabeceraRepository repository;

    @Override
    public ChequeraImpresionCabecera createChequeraImpresionCabecera(ChequeraImpresionCabecera cabecera) {
        return repository.save(cabecera);
    }
}
