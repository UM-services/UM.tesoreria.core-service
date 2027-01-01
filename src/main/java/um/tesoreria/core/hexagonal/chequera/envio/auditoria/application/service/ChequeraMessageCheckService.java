package um.tesoreria.core.hexagonal.chequera.envio.auditoria.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.application.exception.ChequeraMessageCheckException;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.ChequeraMessageCheck;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.ports.out.ChequeraMessageCheckRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChequeraMessageCheckService {

    private final ChequeraMessageCheckRepository repository;

    public ChequeraMessageCheck findByChequeraMessageCheckId(UUID chequeraMessageCheckId) {
        log.debug("Processing ChequeraMessageCheckService.findByChequeraMessageCheckId");
        return repository.findByChequeraMessageCheckId(chequeraMessageCheckId)
                .orElseThrow(() -> new ChequeraMessageCheckException(chequeraMessageCheckId));
    }

    public ChequeraMessageCheck add(ChequeraMessageCheck chequeraMessageCheck) {
        log.debug("Processing ChequeraMessageCheckService.add");
        return repository.save(chequeraMessageCheck);
    }

}
