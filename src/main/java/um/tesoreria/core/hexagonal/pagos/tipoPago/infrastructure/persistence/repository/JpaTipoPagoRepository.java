package um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.persistence.entity.TipoPagoEntity;

@Repository
public interface JpaTipoPagoRepository extends JpaRepository<TipoPagoEntity, Integer> {

}
