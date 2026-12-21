package um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in;

import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;
import java.util.List;

public interface GetAllCategoriaContratadoUseCase {
    List<CategoriaContratado> getAllCategoriaContratado();
}
