package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.ProcesoBajaChequeraCuotaUseCase;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProcesoBajaChequeraCuotaUseCaseImpl implements ProcesoBajaChequeraCuotaUseCase {

    private final ChequeraCuotaService service;

    @Override
    public List<ChequeraCuota> findAllByChequera(Integer facultadId, Integer tipoChequeraId,
                                                 Long chequeraSerieId) {
        return service.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public List<ChequeraCuota> findAllPendientesBaja(Integer facultadId, Integer tipoChequeraId,
                                                     Long chequeraSerieId, Integer alternativaId) {
        return service.findAllPendientesBaja(facultadId, tipoChequeraId, chequeraSerieId, alternativaId);
    }

    @Override
    public void updateBaja(Long chequeraCuotaId, byte baja) {
        ChequeraCuota cuota = service.findByChequeraCuotaId(chequeraCuotaId);
        cuota.setBaja(baja);
        service.update(cuota, chequeraCuotaId);
    }
}
