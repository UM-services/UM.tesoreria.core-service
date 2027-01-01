package um.tesoreria.core.hexagonal.modulo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.modulo.infrastructure.persistence.entity.ModuloEntity;

@Repository
public interface JpaModuloRepository extends JpaRepository<ModuloEntity, Integer> {

}
