package um.tesoreria.core.hexagonal.contable.asiento.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.asiento.application.exception.AsientoException;
import um.tesoreria.core.hexagonal.contable.asiento.domain.model.Asiento;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.out.AsientoRepository;

import java.time.OffsetDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class AsientoService {

    private final AsientoRepository repository;

    public Asiento findByAsiento(OffsetDateTime fecha, Integer orden) {
        log.debug("Processing AsientoService.findByAsiento");
        return repository.findByAsiento(fecha, orden).orElseThrow(() -> new AsientoException(fecha, orden));
    }

    @Transactional
    public void deleteByAsientoId(Long asientoId) {
        log.debug("Processing AsientoService.deleteByAsientoId");
        repository.deleteByAsientoId(asientoId);
        log.debug("Asiento deleted");
    }

    @Transactional
    public Asiento add(Asiento asiento) {
        return repository.save(asiento);
    }

    public Asiento update(Asiento newAsiento, Long asientoId) {
        return repository.findByAsientoId(asientoId).map(asiento -> {
            Asiento actualizado = Asiento.builder()
                    .asientoId(asientoId)
                    .fecha(newAsiento.getFecha())
                    .orden(newAsiento.getOrden())
                    .vinculo(newAsiento.getVinculo())
                    .fechaContra(newAsiento.getFechaContra())
                    .ordenContra(newAsiento.getOrdenContra())
                    .trackId(newAsiento.getTrackId())
                    .build();
            return repository.save(actualizado);
        }).orElseThrow(() -> new AsientoException(asientoId));
    }
}
