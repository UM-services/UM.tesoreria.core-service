package um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.out;

import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.CuotaDeudaPayPerTic;

import java.time.OffsetDateTime;
import java.util.List;

public interface CuotaDeudaPayPerTicRepository {

    List<CuotaDeudaPayPerTic> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta);

}
