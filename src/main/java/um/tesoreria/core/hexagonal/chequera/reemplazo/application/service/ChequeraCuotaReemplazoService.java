package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraCuotaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChequeraCuotaReemplazoService {

    private final ChequeraReemplazoRepository repository;

    public List<ChequeraCuotaReemplazo> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
        return repository.findCuotasByChequera(facultadId, tipoChequeraId, chequeraSerieId, alternativaId);
    }
}
