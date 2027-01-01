package um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in;

import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;
import java.util.Optional;

public interface GetCategoriaContratadoByIdUseCase {
    Optional<CategoriaContratado> getCategoriaContratadoById(Integer categoriaId);
}
