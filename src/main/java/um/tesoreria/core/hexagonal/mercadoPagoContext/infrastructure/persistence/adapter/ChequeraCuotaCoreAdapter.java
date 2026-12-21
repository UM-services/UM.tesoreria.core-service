package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllPendientesUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByIdUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ChequeraCuotaCore;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.ChequeraCuotaCorePort;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraCuotaCoreAdapter implements ChequeraCuotaCorePort {

    private final GetChequeraCuotaByIdUseCase getChequeraCuotaByIdUseCase;
    private final FindAllPendientesUseCase findAllPendientesUseCase;

    @Override
    public Optional<ChequeraCuotaCore> findById(Long chequeraCuotaId) {
        return getChequeraCuotaByIdUseCase.getChequeraCuotaById(chequeraCuotaId).map(this::toCore);
    }

    @Override
    public List<ChequeraCuotaCore> findPendientes(Integer facultadId, Integer tipoChequeraId,
                                                  Long chequeraSerieId, Integer alternativaId) {
        return findAllPendientesUseCase.findAllPendientes(facultadId, tipoChequeraId, chequeraSerieId,
                alternativaId).stream().map(this::toCore).toList();
    }

    private ChequeraCuotaCore toCore(
            um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota c) {
        return new ChequeraCuotaCore(c.getChequeraCuotaId(), c.getFacultadId(), c.getTipoChequeraId(),
                c.getChequeraSerieId(), c.getProductoId(), c.getAlternativaId(), c.getCuotaId(),
                c.getMes(), c.getAnho(), c.getPagado(), c.getBaja(), c.getCompensada(),
                c.getVencimiento1(), c.getImporte1(), c.getVencimiento2(), c.getImporte2(),
                c.getVencimiento3(), c.getImporte3(), c);
    }
}
