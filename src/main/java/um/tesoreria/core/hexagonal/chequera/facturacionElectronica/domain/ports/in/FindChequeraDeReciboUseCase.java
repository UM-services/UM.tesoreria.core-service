package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in;

import java.util.Optional;

public interface FindChequeraDeReciboUseCase {

    Optional<Chequera> findChequeraDeRecibo(Long facturacionElectronicaId);

    record Chequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
    }
}
