package um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asiento.domain.model.Asiento;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.out.AsientoRepository;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.entity.AsientoEntity;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.repository.JpaAsientoRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaAsientoRepositoryAdapter implements AsientoRepository {

    private final JpaAsientoRepository jpaAsientoRepository;

    @Override
    public boolean existsByFechaBetween(OffsetDateTime desde, OffsetDateTime hasta) {
        return jpaAsientoRepository.existsByFechaBetween(desde, hasta);
    }

    @Override
    public Optional<Asiento> findByAsiento(OffsetDateTime fecha, Integer orden) {
        return jpaAsientoRepository.findByFechaAndOrden(fecha, orden).map(this::toDomain);
    }

    @Override
    public Optional<Asiento> findByAsientoId(Long asientoId) {
        return jpaAsientoRepository.findByAsientoId(asientoId).map(this::toDomain);
    }

    @Override
    public Asiento save(Asiento asiento) {
        return toDomain(jpaAsientoRepository.save(toEntity(asiento)));
    }

    @Override
    public void deleteByAsientoId(Long asientoId) {
        jpaAsientoRepository.deleteByAsientoId(asientoId);
    }

    private Asiento toDomain(AsientoEntity entity) {
        if (entity == null) return null;
        return Asiento.builder()
                .asientoId(entity.getAsientoId())
                .fecha(entity.getFecha())
                .orden(entity.getOrden())
                .vinculo(entity.getVinculo())
                .fechaContra(entity.getFechaContra())
                .ordenContra(entity.getOrdenContra())
                .trackId(entity.getTrackId())
                .build();
    }

    private AsientoEntity toEntity(Asiento asiento) {
        if (asiento == null) return null;
        return AsientoEntity.builder()
                .asientoId(asiento.getAsientoId())
                .fecha(asiento.getFecha())
                .orden(asiento.getOrden())
                .vinculo(asiento.getVinculo())
                .fechaContra(asiento.getFechaContra())
                .ordenContra(asiento.getOrdenContra())
                .trackId(asiento.getTrackId())
                .build();
    }
}
