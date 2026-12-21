package um.tesoreria.core.hexagonal.chequera.impresion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.GetLastChequeraImpresionCabeceraByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionCabeceraRepository;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetLastChequeraImpresionCabeceraByUniqueUseCaseImpl implements GetLastChequeraImpresionCabeceraByUniqueUseCase {
    private final ChequeraImpresionCabeceraRepository repository;

    @Override
    public Optional<ChequeraImpresionCabecera> getLastChequeraImpresionCabeceraByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.findFirstByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByChequeraImpresionCabeceraIdDesc(facultadId, tipoChequeraId, chequeraSerieId);
    }
}
