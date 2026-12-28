package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in;

public interface SedeAccessUseCase {
    void validarChequera(Long userId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void validarAlcanceGlobal(Long userId);
}
