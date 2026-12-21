package um.tesoreria.core.hexagonal.chequera.impresion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.GetAllChequeraImpresionCabeceraByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionCabeceraRepository;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllChequeraImpresionCabeceraByChequeraUseCaseImpl implements GetAllChequeraImpresionCabeceraByChequeraUseCase {
    private final ChequeraImpresionCabeceraRepository repository;

    @Override
    public List<ChequeraImpresionCabecera> getAllChequeraImpresionCabeceraByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByChequeraImpresionCabeceraIdDesc(facultadId, tipoChequeraId, chequeraSerieId);
    }
}
