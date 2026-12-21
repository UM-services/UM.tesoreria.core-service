package um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.persistence.entity.CargoMateriaEntity;

@Repository
public interface JpaCargoMateriaRepository extends JpaRepository<CargoMateriaEntity, Integer> {

}
