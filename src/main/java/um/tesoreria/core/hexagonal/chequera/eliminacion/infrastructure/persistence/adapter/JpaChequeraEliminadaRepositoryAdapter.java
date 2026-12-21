package um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.model.ChequeraEliminada;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.out.ChequeraEliminadaRepository;
import um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.persistence.mapper.ChequeraEliminadaMapper;
import um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.persistence.repository.JpaChequeraEliminadaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaChequeraEliminadaRepositoryAdapter implements ChequeraEliminadaRepository {

    private final JpaChequeraEliminadaRepository jpaRepository;
    private final ChequeraEliminadaMapper mapper;

    @Override
    public Optional<ChequeraEliminada> findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId,
                                                                                         Integer tipoChequeraId,
                                                                                         Long chequeraSerieId) {
        return jpaRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId)
                .map(mapper::toDomain);
    }

    @Override
    public ChequeraEliminada save(ChequeraEliminada chequeraEliminada) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(chequeraEliminada)));
    }

}
