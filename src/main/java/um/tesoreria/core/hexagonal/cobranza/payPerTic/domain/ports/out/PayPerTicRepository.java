package um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.out;

import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.PayPerTic;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface PayPerTicRepository {

    List<PayPerTic> findAllByPaymentdateBetween(OffsetDateTime desde, OffsetDateTime hasta);

    Optional<PayPerTic> findByPayperticId(String payperticId);

    Optional<PayPerTic> findById(String payperticId);

    PayPerTic save(PayPerTic payPerTic);

    List<PayPerTic> saveAll(List<PayPerTic> pagos);

}
