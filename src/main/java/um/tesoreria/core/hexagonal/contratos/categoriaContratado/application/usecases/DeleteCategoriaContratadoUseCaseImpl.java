package um.tesoreria.core.hexagonal.contratos.categoriaContratado.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in.DeleteCategoriaContratadoUseCase;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.out.CategoriaContratadoRepository;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;

@Component
@RequiredArgsConstructor
public class DeleteCategoriaContratadoUseCaseImpl implements DeleteCategoriaContratadoUseCase {
    private final CategoriaContratadoRepository repository;

    @Override
    public void deleteCategoriaContratado(Integer categoriaId) {
        repository.deleteById(categoriaId);
    }
}
