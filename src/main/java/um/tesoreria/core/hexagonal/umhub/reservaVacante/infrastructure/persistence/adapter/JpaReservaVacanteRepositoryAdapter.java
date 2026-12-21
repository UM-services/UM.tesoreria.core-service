package um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteRepository;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.persistence.entity.ReservaVacanteEntity;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.persistence.mapper.ReservaVacanteMapper;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.persistence.repository.JpaReservaVacanteRepository;

import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class JpaReservaVacanteRepositoryAdapter implements ReservaVacanteRepository {

    private final JpaReservaVacanteRepository jpaReservaVacanteRepository;
    private final ReservaVacanteMapper reservaVacanteMapper;

    @Override
    public ReservaVacante create(ReservaVacante reservaVacante) {
        log.debug("ReservaVacante -> {}", reservaVacante.getReservaVacanteId());
        ReservaVacanteEntity entity = reservaVacanteMapper.toEntity(reservaVacante);
        ReservaVacanteEntity saved = jpaReservaVacanteRepository.save(entity);
        return reservaVacanteMapper.toDomainModel(saved);
    }

    @Override
    public Optional<ReservaVacante> findByReservaVacanteId(UUID reservaVacanteId) {
        return jpaReservaVacanteRepository.findByReservaVacanteId(reservaVacanteId)
                .map(reservaVacanteMapper::toDomainModel);
    }

    @Override
    public Optional<ReservaVacante> findWithLockByReservaVacanteId(UUID reservaVacanteId) {
        return jpaReservaVacanteRepository.findWithLockByReservaVacanteId(reservaVacanteId)
                .map(reservaVacanteMapper::toDomainModel);
    }

    @Override
    public ReservaVacante update(ReservaVacante reservaVacante, UUID reservaVacanteId) {
        log.debug("Updating ReservaVacante -> {} with ID {}", reservaVacante.getReservaVacanteId(), reservaVacanteId);
        ReservaVacanteEntity entity = jpaReservaVacanteRepository.findByReservaVacanteId(reservaVacanteId)
                .orElseThrow(() -> new RuntimeException("ReservaVacante not found for id: " + reservaVacanteId));
        
        entity.setEstado(reservaVacante.getEstado());
        entity.setImporte(reservaVacante.getImporte());
        entity.setVencimiento(reservaVacante.getVencimiento());
        
        ReservaVacanteEntity saved = jpaReservaVacanteRepository.save(entity);
        return reservaVacanteMapper.toDomainModel(saved);
    }

    @Override
    public ReservaVacante updateNotificacionPago(ReservaVacante reservaVacante, UUID reservaVacanteId) {
        ReservaVacanteEntity entity = jpaReservaVacanteRepository.findByReservaVacanteId(reservaVacanteId)
                .orElseThrow(() -> new RuntimeException("ReservaVacante not found for id: " + reservaVacanteId));

        entity.setNotificacionPago(reservaVacante.getNotificacionPago());

        ReservaVacanteEntity saved = jpaReservaVacanteRepository.save(entity);
        return reservaVacanteMapper.toDomainModel(saved);
    }
}
