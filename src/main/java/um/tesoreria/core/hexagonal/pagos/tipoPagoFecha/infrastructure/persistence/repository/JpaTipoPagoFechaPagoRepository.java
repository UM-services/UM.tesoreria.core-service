package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.persistence.entity.TipoPagoFechaPagoEntity;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface JpaTipoPagoFechaPagoRepository extends JpaRepository<TipoPagoFechaPagoEntity, String> {

    List<TipoPagoFechaPagoEntity> findAllByFechaPago(OffsetDateTime fechaPago);
}
