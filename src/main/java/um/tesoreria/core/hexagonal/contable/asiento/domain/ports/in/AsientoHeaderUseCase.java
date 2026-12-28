package um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface AsientoHeaderUseCase {

    void create(OffsetDateTime fecha, Integer orden, String vinculo, Long trackId);

    Optional<Header> find(OffsetDateTime fecha, Integer orden);

    void update(Long asientoId, OffsetDateTime fecha, Integer orden, String vinculo,
                OffsetDateTime fechaContra, Integer ordenContra, Long trackId);

    void deleteById(Long asientoId);

    boolean hasContra(OffsetDateTime fecha, Integer orden);

    void markContra(OffsetDateTime fecha, Integer orden, OffsetDateTime fechaContra, Integer ordenContra);

    void delete(OffsetDateTime fecha, Integer orden);

    /** Crea la cabecera si falta o corrige su vínculo si ya existe. */
    void ensureVinculo(OffsetDateTime fecha, Integer orden, String vinculo);

    record Header(Long asientoId, OffsetDateTime fecha, Integer orden, String vinculo,
                  OffsetDateTime fechaContra, Integer ordenContra, Long trackId) {
    }
}
