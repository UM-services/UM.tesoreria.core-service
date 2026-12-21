package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoExcluido;

import java.util.List;

public interface ContratoExcluidoRepository {
    List<ContratoExcluido> findAll();
}
