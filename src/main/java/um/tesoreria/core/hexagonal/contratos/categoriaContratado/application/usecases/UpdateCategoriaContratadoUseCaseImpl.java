package um.tesoreria.core.hexagonal.contratos.categoriaContratado.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in.UpdateCategoriaContratadoUseCase;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.out.CategoriaContratadoRepository;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;

@Component
@RequiredArgsConstructor
public class UpdateCategoriaContratadoUseCaseImpl implements UpdateCategoriaContratadoUseCase {
    private final CategoriaContratadoRepository repository;

    @Override
    public CategoriaContratado updateCategoriaContratado(CategoriaContratado categoria) {
        return repository.save(categoria);
    }
}
