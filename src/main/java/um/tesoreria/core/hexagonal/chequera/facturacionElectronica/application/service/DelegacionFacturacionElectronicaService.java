package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.ChequeraFacturacionElectronicaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.DelegacionFacturacionElectronicaRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DelegacionFacturacionElectronicaService {

    private final DelegacionFacturacionElectronicaRepository repository;

    public Optional<DelegacionFacturacionElectronica> findOptionalByChequeraId(Long chequeraId) {
        return repository.findByChequeraId(chequeraId);
    }

    public DelegacionFacturacionElectronica findByChequeraId(Long chequeraId) {
        return repository.findByChequeraId(chequeraId)
                .orElseThrow(() -> new ChequeraFacturacionElectronicaException(chequeraId, true));
    }

    public DelegacionFacturacionElectronica add(DelegacionFacturacionElectronica delegacion) {
        delegacion.setChequeraFacturacionElectronicaId(null);
        return repository.save(delegacion);
    }

    public DelegacionFacturacionElectronica update(DelegacionFacturacionElectronica newDelegacion,
                                                    Long chequeraFacturacionElectronicaId) {
        newDelegacion.setChequeraFacturacionElectronicaId(chequeraFacturacionElectronicaId);
        return repository.save(newDelegacion);
    }

    @Transactional
    public void deleteByChequeraFacturacionElectronicaId(Long chequeraFacturacionElectronicaId) {
        repository.deleteById(chequeraFacturacionElectronicaId);
    }

}
