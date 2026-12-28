package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraSede;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out.TipoChequeraSedeRepository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.mapper.TipoChequeraViewMapper;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.repository.JpaTipoChequeraSedeRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaTipoChequeraSedeRepositoryAdapter implements TipoChequeraSedeRepository {

    private final JpaTipoChequeraSedeRepository jpaRepository;
    private final TipoChequeraViewMapper mapper;

    @Override
    public List<TipoChequeraSede> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<TipoChequeraSede> findAllByGeograficaId(Integer geograficaId) {
        return jpaRepository.findAllByGeograficaId(geograficaId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<TipoChequeraSede> findAllByIds(List<Integer> tipoChequeraIds) {
        return jpaRepository.findAllById(tipoChequeraIds).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<TipoChequeraSede> findAllByTipoChequeraIdInAndClaseChequeraIdIn(List<Integer> tipoChequeraIds,
                                                                               List<Integer> claseChequeraIds) {
        return jpaRepository.findAllByTipoChequeraIdInAndClaseChequeraIdIn(tipoChequeraIds, claseChequeraIds)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<TipoChequeraSede> findByTipoChequeraId(Integer tipoChequeraId) {
        return jpaRepository.findByTipoChequeraId(tipoChequeraId).map(mapper::toDomain);
    }
}
