package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoExcluido;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoExcluidoRepository;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper.ContratoExcluidoMapper;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.repository.JpaContratoExcluidoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaContratoExcluidoRepositoryAdapter implements ContratoExcluidoRepository {
    private final JpaContratoExcluidoRepository jpa;
    private final ContratoExcluidoMapper mapper;

    @Override public List<ContratoExcluido> findAll() {
        return jpa.findAll().stream().map(mapper::toDomain).toList();
    }
}
