package um.tesoreria.core.hexagonal.contratos.categoriaContratado.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in.CreateCategoriaContratadoUseCase;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.out.CategoriaContratadoRepository;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;

@Component
@RequiredArgsConstructor
public class CreateCategoriaContratadoUseCaseImpl implements CreateCategoriaContratadoUseCase {
    private final CategoriaContratadoRepository repository;

    @Override
    public CategoriaContratado createCategoriaContratado(CategoriaContratado categoria) {
        return repository.save(categoria);
    }
}
