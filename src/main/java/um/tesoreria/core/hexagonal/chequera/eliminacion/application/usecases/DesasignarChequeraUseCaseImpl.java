package um.tesoreria.core.hexagonal.chequera.eliminacion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.DesasignarChequeraUseCase;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DesasignarChequeraUseCaseImpl implements DesasignarChequeraUseCase {

    private final ChequeraSerieService chequeraSerieService;

    @Override
    @Transactional
    public void desasignar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        ChequeraSerie serie = chequeraSerieService.findByUnique(facultadId, tipoChequeraId, chequeraSerieId);
        serie.setPersonaId(BigDecimal.ZERO);
        serie.setDocumentoId(0);
        chequeraSerieService.update(serie, serie.getChequeraId());
    }

}
