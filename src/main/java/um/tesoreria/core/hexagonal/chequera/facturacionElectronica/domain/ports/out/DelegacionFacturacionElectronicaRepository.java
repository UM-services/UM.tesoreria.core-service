package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;

import java.util.Optional;

public interface DelegacionFacturacionElectronicaRepository {

    Optional<DelegacionFacturacionElectronica> findByChequeraId(Long chequeraId);

    DelegacionFacturacionElectronica save(DelegacionFacturacionElectronica delegacion);

    void deleteById(Long chequeraFacturacionElectronicaId);
}
