package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.persistence.entity.CoeficienteInflacionEntity;

import java.util.Optional;

@Repository
public interface JpaCoeficienteInflacionRepository extends JpaRepository<CoeficienteInflacionEntity, Long> {

    Optional<CoeficienteInflacionEntity> findByAnhoAndMes(Integer anho, Integer mes);

}
