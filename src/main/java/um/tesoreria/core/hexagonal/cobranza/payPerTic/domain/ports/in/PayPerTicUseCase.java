package um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in;

import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.PayPerTic;

import java.time.OffsetDateTime;
import java.util.List;

public interface PayPerTicUseCase {

    List<PayPerTic> findAllByPeriodo(OffsetDateTime desde, OffsetDateTime hasta);

    PayPerTic findByPayperticId(String payperticId);

    PayPerTic update(PayPerTic newPaypertic, String payperticId);

    List<PayPerTic> saveAll(List<PayPerTic> pagos);

    List<PayPerTic> findPendientesByPeriodo(OffsetDateTime desde, OffsetDateTime hasta);

    void marcarImportado(String payperticId);

}
