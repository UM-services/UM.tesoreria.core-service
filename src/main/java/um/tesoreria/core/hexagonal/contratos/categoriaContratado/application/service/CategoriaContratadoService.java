package um.tesoreria.core.hexagonal.contratos.categoriaContratado.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in.*;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoriaContratadoService {

    private final GetAllCategoriaContratadoUseCase getAllUseCase;
    private final GetCategoriaContratadoByIdUseCase getByIdUseCase;
    private final CreateCategoriaContratadoUseCase createUseCase;
    private final UpdateCategoriaContratadoUseCase updateUseCase;
    private final DeleteCategoriaContratadoUseCase deleteUseCase;

    public List<CategoriaContratado> findAll() {
        return getAllUseCase.getAllCategoriaContratado();
    }

    public Optional<CategoriaContratado> findById(Integer categoriaId) {
        return getByIdUseCase.getCategoriaContratadoById(categoriaId);
    }

    public CategoriaContratado create(CategoriaContratado categoria) {
        return createUseCase.createCategoriaContratado(categoria);
    }

    public CategoriaContratado update(CategoriaContratado categoria) {
        return updateUseCase.updateCategoriaContratado(categoria);
    }

    public void delete(Integer categoriaId) {
        deleteUseCase.deleteCategoriaContratado(categoriaId);
    }
}
