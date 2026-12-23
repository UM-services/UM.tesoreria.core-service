package um.tesoreria.core.hexagonal.contratos.contrato.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoExcluido;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoExcluidoUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoExcluidoRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratoExcluidoService implements ContratoExcluidoUseCase {
    private final ContratoExcluidoRepository repository;

    @Override
    public List<ContratoExcluido> findAll() {
        return repository.findAll();
    }
}
