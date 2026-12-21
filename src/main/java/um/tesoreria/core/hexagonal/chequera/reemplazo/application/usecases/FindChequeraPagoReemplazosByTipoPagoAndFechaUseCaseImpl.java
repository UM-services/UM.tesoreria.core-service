package um.tesoreria.core.hexagonal.chequera.reemplazo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.service.ChequeraPagoReemplazoService;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraPagoReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.in.FindChequeraPagoReemplazosByTipoPagoAndFechaUseCase;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FindChequeraPagoReemplazosByTipoPagoAndFechaUseCaseImpl
        implements FindChequeraPagoReemplazosByTipoPagoAndFechaUseCase {

    private final ChequeraPagoReemplazoService service;

    @Override
    public List<ChequeraPagoReemplazo> findReemplazos(Integer tipoPagoId, OffsetDateTime fecha) {
        return service.findAllByTipoPagoIdAndFechaAcreditacion(tipoPagoId, fecha);
    }
}
