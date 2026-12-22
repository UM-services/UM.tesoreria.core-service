package um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.entity.AsientoEntity;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.repository.JpaAsientoRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AsientoHeaderAdapter implements AsientoHeaderUseCase {

    private final JpaAsientoRepository repository;

    @Override
    public void create(OffsetDateTime fecha, Integer orden, String vinculo, Long trackId) {
        repository.save(AsientoEntity.builder()
                .fecha(fecha)
                .orden(orden)
                .vinculo(vinculo)
                .trackId(trackId)
                .build());
    }

    @Override
    public Optional<Header> find(OffsetDateTime fecha, Integer orden) {
        return repository.findByFechaAndOrden(fecha, orden)
                .map(asiento -> new Header(asiento.getAsientoId(), asiento.getFecha(), asiento.getOrden(),
                        asiento.getVinculo(), asiento.getFechaContra(), asiento.getOrdenContra(),
                        asiento.getTrackId()));
    }

    @Override
    public void update(Long asientoId, OffsetDateTime fecha, Integer orden, String vinculo,
                       OffsetDateTime fechaContra, Integer ordenContra, Long trackId) {
        AsientoEntity asiento = repository.findByAsientoId(asientoId)
                .orElseThrow(() -> new IllegalStateException("No existe el asiento " + asientoId));
        asiento.setFecha(fecha);
        asiento.setOrden(orden);
        asiento.setVinculo(vinculo);
        asiento.setFechaContra(fechaContra);
        asiento.setOrdenContra(ordenContra);
        asiento.setTrackId(trackId);
        repository.save(asiento);
    }

    @Override
    public void deleteById(Long asientoId) {
        repository.deleteByAsientoId(asientoId);
    }

    @Override
    public boolean hasContra(OffsetDateTime fecha, Integer orden) {
        return repository.findByFechaAndOrden(fecha, orden)
                .map(asiento -> asiento.getFechaContra() != null)
                .orElse(false);
    }

    @Override
    public void markContra(OffsetDateTime fecha, Integer orden, OffsetDateTime fechaContra, Integer ordenContra) {
        repository.findByFechaAndOrden(fecha, orden).ifPresentOrElse(asiento -> {
            asiento.setFechaContra(fechaContra);
            asiento.setOrdenContra(ordenContra);
            repository.save(asiento);
        }, () -> repository.save(AsientoEntity.builder()
                .fecha(fecha).orden(orden).vinculo("contraasiento")
                .fechaContra(fechaContra).ordenContra(ordenContra).build()));
    }

    @Override
    public void delete(OffsetDateTime fecha, Integer orden) {
        repository.findByFechaAndOrden(fecha, orden)
                .ifPresent(asiento -> repository.deleteByAsientoId(asiento.getAsientoId()));
    }

    @Override
    public void ensureVinculo(OffsetDateTime fecha, Integer orden, String vinculo) {
        repository.findByFechaAndOrden(fecha, orden).ifPresentOrElse(asiento -> {
            if (!java.util.Objects.equals(vinculo, asiento.getVinculo())) {
                asiento.setVinculo(vinculo);
                repository.save(asiento);
            }
        }, () -> repository.save(AsientoEntity.builder()
                .fecha(fecha).orden(orden).vinculo(vinculo).build()));
    }
}
