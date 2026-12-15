package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out;

public interface SedeAccessPort {

    void validarChequera(Long userId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void validarAlcanceGlobal(Long userId);
}
