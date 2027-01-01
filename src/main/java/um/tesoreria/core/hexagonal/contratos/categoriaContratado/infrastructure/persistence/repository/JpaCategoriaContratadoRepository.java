package um.tesoreria.core.hexagonal.contratos.categoriaContratado.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.infrastructure.persistence.entity.CategoriaContratadoEntity;

@Repository
public interface JpaCategoriaContratadoRepository extends JpaRepository<CategoriaContratadoEntity, Integer> {

}
