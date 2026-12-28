package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.FacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity.FacturacionElectronicaEntity;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.mapper.FacturacionElectronicaMapper;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.repository.JpaFacturacionElectronicaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FacturacionElectronicaRepositoryAdapter implements FacturacionElectronicaRepository {

    private final JpaFacturacionElectronicaRepository repository;
    private final FacturacionElectronicaMapper mapper;

    @Override
    public List<FacturacionElectronica> findAllByChequeraPagoIdIn(List<Long> chequeraPagoIds) {
        if (chequeraPagoIds == null || chequeraPagoIds.isEmpty()) {
            return List.of();
        }
        return repository.findAllByChequeraPagoIdIn(chequeraPagoIds).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<FacturacionElectronica> findAllByFechaReciboBetween(OffsetDateTime fechaDesde,
                                                                    OffsetDateTime fechaHasta) {
        return repository
                .findAllByFechaReciboBetweenOrderByFechaReciboAscFacturacionElectronicaIdAsc(fechaDesde, fechaHasta)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<FacturacionElectronica> findByFacturacionElectronicaId(Long facturacionElectronicaId) {
        return repository.findByFacturacionElectronicaId(facturacionElectronicaId).map(mapper::toDomain);
    }

    @Override
    public Optional<FacturacionElectronica> findByChequeraPagoId(Long chequeraPagoId) {
        return repository.findByChequeraPagoId(chequeraPagoId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByChequeraPagoId(Long chequeraPagoId) {
        return repository.existsByChequeraPagoId(chequeraPagoId);
    }

    @Override
    public Optional<FacturacionElectronica> findTopByComprobanteIdAndNumeroComprobanteIsNotNullOrderByNumeroComprobanteDesc(
            Integer comprobanteId) {
        return repository
                .findTopByComprobanteIdAndNumeroComprobanteIsNotNullOrderByNumeroComprobanteDesc(comprobanteId)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional
    public FacturacionElectronica save(FacturacionElectronica facturacionElectronica) {
        FacturacionElectronicaEntity entity;
        if (facturacionElectronica.getFacturacionElectronicaId() != null) {
            entity = repository.findByFacturacionElectronicaId(facturacionElectronica.getFacturacionElectronicaId())
                    .orElseGet(() -> mapper.toEntity(facturacionElectronica));
            mapper.copyBusinessFields(entity, facturacionElectronica);
        } else {
            entity = mapper.toEntity(facturacionElectronica);
        }
        return mapper.toDomain(repository.save(entity));
    }

    @Override
    @Transactional
    public List<FacturacionElectronica> saveAll(List<FacturacionElectronica> facturaciones) {
        List<FacturacionElectronicaEntity> entities = facturaciones.stream()
                .map(mapper::toEntity).toList();
        return repository.saveAll(entities).stream().map(mapper::toDomain).toList();
    }
}
