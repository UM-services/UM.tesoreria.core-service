package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraSerieReemplazoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoRepository;

@Service
@RequiredArgsConstructor
public class ChequeraSerieReemplazoService {

    private final ChequeraReemplazoRepository repository;

    public ChequeraSerieReemplazo findByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.findSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new ChequeraSerieReemplazoException(facultadId, tipoChequeraId, chequeraSerieId));
    }
}
