package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByTipoPagoAndFechaPagoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FindPagosByTipoPagoAndFechaPagoUseCaseImpl implements FindPagosByTipoPagoAndFechaPagoUseCase {

    private final ChequeraPagoRepository repository;

    @Override
    public List<ChequeraPago> findPagosByTipoPagoAndFechaPago(Integer tipoPagoId, OffsetDateTime fechaPago) {
        OffsetDateTime fechaInicio = fechaPago.withHour(0).withMinute(0).withSecond(0).withNano(0);
        // Tope exclusivo: el día siguiente a las 00:00. Evita que el redondeo de
        // 23:59:59.999999999 a DATETIME(0) incluya los pagos de la medianoche siguiente.
        OffsetDateTime fechaFin = fechaInicio.plusDays(1);
        return repository.findAllByTipoPagoAndFechaGreaterThanEqualAndFechaLessThan(
                tipoPagoId, fechaInicio, fechaFin);
    }

}
