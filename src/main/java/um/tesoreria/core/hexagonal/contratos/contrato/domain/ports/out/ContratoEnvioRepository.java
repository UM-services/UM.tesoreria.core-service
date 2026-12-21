package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoEnvioResumen;

import java.time.OffsetDateTime;
import java.util.List;

public interface ContratoEnvioRepository {
    List<ContratoEnvioResumen> findResumen(OffsetDateTime desde, OffsetDateTime hasta);
}
