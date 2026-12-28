package um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in;

import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;

public interface UpdateCategoriaContratadoUseCase {
    CategoriaContratado updateCategoriaContratado(CategoriaContratado categoria);
}
