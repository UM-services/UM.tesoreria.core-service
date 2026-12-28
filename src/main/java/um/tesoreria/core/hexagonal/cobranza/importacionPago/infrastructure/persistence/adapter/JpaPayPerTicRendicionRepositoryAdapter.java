package um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.RendicionPayPerTic;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out.PayPerTicRendicionRepository;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in.PayPerTicUseCase;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Adaptador del slice sobre la tabla {@code paypertic}, resuelta a través del puerto público
 * de {@code cobranza/payPerTic}; el dominio del slice sólo ve {@link RendicionPayPerTic}.
 */
@Component
@RequiredArgsConstructor
public class JpaPayPerTicRendicionRepositoryAdapter implements PayPerTicRendicionRepository {

    private final PayPerTicUseCase payPerTicUseCase;

    @Override
    public List<RendicionPayPerTic> findPendientesByPeriodo(OffsetDateTime desde, OffsetDateTime hasta) {
        return payPerTicUseCase.findPendientesByPeriodo(desde, hasta).stream()
                .map(pago -> new RendicionPayPerTic(
                        pago.getPayperticId(),
                        pago.getExternaltransactionId(),
                        pago.getAmount(),
                        pago.getPaymentdate(),
                        pago.getAccreditationdate(),
                        pago.getDuedate()))
                .toList();
    }

    @Override
    public void marcarImportado(String payperticId) {
        payPerTicUseCase.marcarImportado(payperticId);
    }

}
