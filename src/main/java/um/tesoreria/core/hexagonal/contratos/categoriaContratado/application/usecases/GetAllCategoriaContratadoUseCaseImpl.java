package um.tesoreria.core.hexagonal.contratos.categoriaContratado.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in.GetAllCategoriaContratadoUseCase;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.out.CategoriaContratadoRepository;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllCategoriaContratadoUseCaseImpl implements GetAllCategoriaContratadoUseCase {
    private final CategoriaContratadoRepository repository;

    @Override
    public List<CategoriaContratado> getAllCategoriaContratado() {
        return repository.findAll();
    }
}
