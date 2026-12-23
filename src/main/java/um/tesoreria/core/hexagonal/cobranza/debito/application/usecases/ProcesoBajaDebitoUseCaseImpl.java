package um.tesoreria.core.hexagonal.cobranza.debito.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.debito.application.service.DebitoService;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.ProcesoBajaDebitoUseCase;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProcesoBajaDebitoUseCaseImpl implements ProcesoBajaDebitoUseCase {

    private final DebitoService service;

    @Override
    public List<Debito> findAllAsociados(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                         Integer productoId, Integer alternativaId, Integer cuotaId) {
        return service.findAllAsociados(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId,
                cuotaId);
    }

    @Override
    public void updateFechaBaja(Long debitoId, OffsetDateTime fechaBaja) {
        Debito debito = service.findByDebitoId(debitoId);
        debito.setFechaBaja(fechaBaja);
        service.update(debito, debitoId);
    }
}
