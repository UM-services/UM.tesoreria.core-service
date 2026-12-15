package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in;

public interface DeleteDelegacionFacturacionElectronicaUseCase {

    void delete(Long userId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
