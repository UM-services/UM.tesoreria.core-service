package um.tesoreria.core.hexagonal.contable.asiento.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.asiento.domain.model.Asiento;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface AsientoRepository {
    boolean existsByFechaBetween(OffsetDateTime desde, OffsetDateTime hasta);

    Optional<Asiento> findByAsiento(OffsetDateTime fecha, Integer orden);

    Optional<Asiento> findByAsientoId(Long asientoId);

    Asiento save(Asiento asiento);

    void deleteByAsientoId(Long asientoId);
}
