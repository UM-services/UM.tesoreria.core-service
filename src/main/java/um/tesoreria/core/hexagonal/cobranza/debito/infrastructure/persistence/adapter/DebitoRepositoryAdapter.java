package um.tesoreria.core.hexagonal.cobranza.debito.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.out.DebitoRepository;
import um.tesoreria.core.hexagonal.cobranza.debito.infrastructure.persistence.entity.DebitoEntity;
import um.tesoreria.core.hexagonal.cobranza.debito.infrastructure.persistence.mapper.DebitoMapper;
import um.tesoreria.core.hexagonal.cobranza.debito.infrastructure.persistence.repository.JpaDebitoRepository;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DebitoRepositoryAdapter implements DebitoRepository {

    private final JpaDebitoRepository repository;
    private final DebitoMapper mapper;

    @Override
    public List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndDebitoTipoId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer debitoTipoId) {
        return repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndDebitoTipoIdOrderByProductoIdAscAlternativaIdAscCuotaIdAsc(
                        facultadId, tipoChequeraId, chequeraSerieId, debitoTipoId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId,
                                                                              Integer tipoChequeraId,
                                                                              Long chequeraSerieId) {
        return repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByProductoIdAscAlternativaIdAscCuotaIdAsc(
                        facultadId, tipoChequeraId, chequeraSerieId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByFechaEnvioAndDebitoTipoId(OffsetDateTime fechaEnvio, Integer debitoTipoId) {
        return repository.findAllByFechaEnvioAndDebitoTipoId(fechaEnvio, debitoTipoId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByFechaVencimientoBetweenAndFechaBajaAndFechaEnvioAndDebitoTipoId(
            OffsetDateTime desde, OffsetDateTime hasta, OffsetDateTime fechaBaja, OffsetDateTime fechaEnvio,
            Integer debitoTipoId) {
        return repository.findAllByFechaVencimientoBetweenAndFechaBajaAndFechaEnvioAndDebitoTipoId(desde,
                hasta, fechaBaja, fechaEnvio, debitoTipoId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndFechaEnvioNotNullAndDebitoTipoId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId, Integer debitoTipoId) {
        return repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndFechaEnvioNotNullAndDebitoTipoId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, debitoTipoId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndFechaVencimientoGreaterThanEqualAndFechaBajaIsNullAndFechaEnvioIsNull(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, OffsetDateTime fechaVencimiento) {
        return repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndFechaVencimientoGreaterThanEqualAndFechaBajaIsNullAndFechaEnvioIsNull(
                        facultadId, tipoChequeraId, chequeraSerieId, fechaVencimiento)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByFechaVencimientoBetweenAndFechaEnvioIsNullAndFechaBajaIsNullAndCbuLikeAndDebitoTipoId(
            OffsetDateTime desde, OffsetDateTime hasta, String cbu, Integer debitoTipoId) {
        return repository
                .findAllByFechaVencimientoBetweenAndFechaEnvioIsNullAndFechaBajaIsNullAndCbuLikeAndDebitoTipoId(
                        desde, hasta, cbu, debitoTipoId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByFechaVencimientoBetweenAndFechaEnvioIsNullAndFechaBajaIsNullAndCbuNotLikeAndDebitoTipoId(
            OffsetDateTime desde, OffsetDateTime hasta, String cbu, Integer debitoTipoId) {
        return repository
                .findAllByFechaVencimientoBetweenAndFechaEnvioIsNullAndFechaBajaIsNullAndCbuNotLikeAndDebitoTipoId(
                        desde, hasta, cbu, debitoTipoId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByFechaEnvioAndCbuLikeAndDebitoTipoId(OffsetDateTime fechaEnvio, String cbu,
                                                                     Integer debitoTipoId) {
        return repository.findAllByFechaEnvioAndCbuLikeAndDebitoTipoId(fechaEnvio, cbu, debitoTipoId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByFechaEnvioAndCbuNotLikeAndDebitoTipoId(OffsetDateTime fechaEnvio, String cbu,
                                                                        Integer debitoTipoId) {
        return repository.findAllByFechaEnvioAndCbuNotLikeAndDebitoTipoId(fechaEnvio, cbu, debitoTipoId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndDebitoTipoId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId,
            Integer debitoTipoId) {
        return repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndDebitoTipoId(
                        facultadId, tipoChequeraId, chequeraSerieId, alternativaId, debitoTipoId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId, Integer cuotaId) {
        return repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByCbuAndDebitoTipoId(String cbu, Integer debitoTipoId) {
        return repository.findAllByCbuAndDebitoTipoId(cbu, debitoTipoId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<Debito> findAllByNumeroTarjetaAndDebitoTipoId(String numeroTarjeta, Integer debitoTipoId) {
        return repository.findAllByNumeroTarjetaAndDebitoTipoId(numeroTarjeta, debitoTipoId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Debito> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaIdAndDebitoTipoId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId, Integer cuotaId, Integer debitoTipoId) {
        return repository
                .findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaIdAndDebitoTipoId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId,
                        debitoTipoId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Debito> findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdOrderByFechaVencimientoDesc(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
        return repository
                .findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdOrderByFechaVencimientoDesc(
                        facultadId, tipoChequeraId, chequeraSerieId, alternativaId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Debito> findTop1ByCbuStartingWithAndCbuEndingWithAndFechaBajaIsNullOrderByDebitoIdDesc(
            String cbu1, String cbu2) {
        return repository
                .findTop1ByCbuStartingWithAndCbuEndingWithAndFechaBajaIsNullOrderByDebitoIdDesc(cbu1, cbu2)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Debito> findByDebitoId(Long debitoId) {
        return repository.findByDebitoId(debitoId).map(mapper::toDomain);
    }

    @Override
    public List<Debito> findAllByArchivoBancoIdIn(Collection<Long> archivoBancoIds) {
        if (archivoBancoIds == null || archivoBancoIds.isEmpty()) {
            return List.of();
        }
        return repository.findAllByArchivoBancoIdIn(archivoBancoIds).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public Debito save(Debito debito) {
        DebitoEntity entity;
        if (debito.getDebitoId() != null) {
            entity = repository.findByDebitoId(debito.getDebitoId())
                    .orElseGet(() -> mapper.toEntity(debito));
            mapper.copyBusinessFields(entity, debito);
        } else {
            entity = mapper.toEntity(debito);
        }
        return mapper.toDomain(repository.save(entity));
    }

    @Override
    @Transactional
    public List<Debito> saveAll(List<Debito> debitos) {
        return repository.saveAll(debitos.stream().map(mapper::toEntity).toList()).stream()
                .map(mapper::toDomain).toList();
    }
}
