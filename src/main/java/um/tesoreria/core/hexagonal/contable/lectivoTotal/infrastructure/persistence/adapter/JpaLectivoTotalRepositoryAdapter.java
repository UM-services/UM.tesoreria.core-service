package um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.model.LectivoTotal;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.ports.out.LectivoTotalRepository;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.persistence.mapper.LectivoTotalMapper;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.persistence.repository.JpaLectivoTotalRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaLectivoTotalRepositoryAdapter implements LectivoTotalRepository {

    private final JpaLectivoTotalRepository jpaRepository;
    private final LectivoTotalMapper mapper;

    @Override
    public List<LectivoTotal> findAllByFacultadId(Integer facultadId) {
        return jpaRepository.findAllByFacultadId(facultadId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<LectivoTotal> findAllByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId) {
        return jpaRepository.findAllByFacultadIdAndLectivoId(facultadId, lectivoId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<LectivoTotal> findAllByFacultadIdAndLectivoIdAndTipoChequeraId(Integer facultadId, Integer lectivoId,
                                                                                Integer tipoChequeraId) {
        return jpaRepository.findAllByFacultadIdAndLectivoIdAndTipoChequeraId(facultadId, lectivoId, tipoChequeraId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<LectivoTotal> findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoId(
            Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer productoId) {
        return jpaRepository.findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoId(facultadId, lectivoId,
                tipoChequeraId, productoId).map(mapper::toDomain);
    }

}
