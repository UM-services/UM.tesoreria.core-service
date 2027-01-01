package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieControl;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieControlRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper.ChequeraSerieControlMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraSerieControlRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaChequeraSerieControlRepositoryAdapter implements ChequeraSerieControlRepository {

    private final JpaChequeraSerieControlRepository jpaRepository;
    private final ChequeraSerieControlMapper mapper;

    @Override
    public Optional<ChequeraSerieControl> findTopByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(
            Integer facultadId, Integer tipoChequeraId) {
        return jpaRepository.findTopByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(facultadId, tipoChequeraId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<ChequeraSerieControl> findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return jpaRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId).map(mapper::toDomain);
    }

    @Override
    public Optional<ChequeraSerieControl> findFirstByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDescForUpdate(
            Integer facultadId, Integer tipoChequeraId) {
        return jpaRepository.findFirstByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(facultadId,
                tipoChequeraId).map(mapper::toDomain);
    }

    @Override
    public Optional<ChequeraSerieControl> findByChequeraSerieControlId(Long chequeraSerieControlId) {
        return jpaRepository.findByChequeraSerieControlId(chequeraSerieControlId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
                                                                        Long chequeraSerieId) {
        return jpaRepository.existsByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    @Override
    public ChequeraSerieControl save(ChequeraSerieControl chequeraSerieControl) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(chequeraSerieControl)));
    }

    @Override
    public ChequeraSerieControl saveAndFlush(ChequeraSerieControl chequeraSerieControl) {
        return mapper.toDomain(jpaRepository.saveAndFlush(mapper.toEntity(chequeraSerieControl)));
    }

}
