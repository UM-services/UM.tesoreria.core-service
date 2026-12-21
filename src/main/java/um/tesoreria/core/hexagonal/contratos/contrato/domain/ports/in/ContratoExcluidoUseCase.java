package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoExcluido;

import java.util.List;

public interface ContratoExcluidoUseCase {
    List<ContratoExcluido> findAll();
}
