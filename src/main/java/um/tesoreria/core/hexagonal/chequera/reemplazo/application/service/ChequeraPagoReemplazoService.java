package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraPagoReemplazoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraPagoReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChequeraPagoReemplazoService {

    private final ChequeraReemplazoRepository repository;

    public List<ChequeraPagoReemplazo> findAllByTipoPagoIdAndFechaAcreditacion(Integer tipoPagoId,
                                                                              OffsetDateTime fecha) {
        return repository.findPagosByTipoPagoAndAcreditacion(tipoPagoId, fecha);
    }

    public ChequeraPagoReemplazo findByChequeraPagoReemplazoId(Long chequeraPagoReemplazoId) {
        return repository.findPagoById(chequeraPagoReemplazoId)
                .orElseThrow(() -> new ChequeraPagoReemplazoException(chequeraPagoReemplazoId));
    }
}
