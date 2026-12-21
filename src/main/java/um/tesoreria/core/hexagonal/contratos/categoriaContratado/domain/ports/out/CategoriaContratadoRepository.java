package um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.out;

import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;
import java.util.List;
import java.util.Optional;

public interface CategoriaContratadoRepository {
    List<CategoriaContratado> findAll();
    Optional<CategoriaContratado> findById(Integer categoriaId);
    CategoriaContratado save(CategoriaContratado categoria);
    void deleteById(Integer categoriaId);
}
