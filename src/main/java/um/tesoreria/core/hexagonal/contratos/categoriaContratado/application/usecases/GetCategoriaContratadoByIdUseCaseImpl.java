package um.tesoreria.core.hexagonal.contratos.categoriaContratado.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in.GetCategoriaContratadoByIdUseCase;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.out.CategoriaContratadoRepository;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetCategoriaContratadoByIdUseCaseImpl implements GetCategoriaContratadoByIdUseCase {
    private final CategoriaContratadoRepository repository;

    @Override
    public Optional<CategoriaContratado> getCategoriaContratadoById(Integer categoriaId) {
        return repository.findById(categoriaId);
    }
}
