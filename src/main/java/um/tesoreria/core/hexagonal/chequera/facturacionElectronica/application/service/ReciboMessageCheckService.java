package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.ReciboMessageCheckException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboMessageCheck;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.ReciboMessageCheckRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReciboMessageCheckService {

    private final ReciboMessageCheckRepository repository;

    public ReciboMessageCheck findByReciboMessageCheckId(UUID reciboMessageCheckId) {
        log.debug("Processing ReciboMessageCheckService.findByReciboMessageCheckId");
        return repository.findByReciboMessageCheckId(reciboMessageCheckId)
                .orElseThrow(() -> new ReciboMessageCheckException(reciboMessageCheckId));
    }

    public ReciboMessageCheck add(ReciboMessageCheck reciboMessageCheck) {
        log.debug("Processing ReciboMessageCheckService.add");
        return repository.save(reciboMessageCheck);
    }

}
