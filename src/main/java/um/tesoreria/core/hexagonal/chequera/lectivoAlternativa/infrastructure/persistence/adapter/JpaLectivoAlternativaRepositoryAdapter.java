package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.out.LectivoAlternativaRepository;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.persistence.mapper.LectivoAlternativaMapper;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.persistence.repository.JpaLectivoAlternativaRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaLectivoAlternativaRepositoryAdapter implements LectivoAlternativaRepository {

    private final JpaLectivoAlternativaRepository jpaRepository;
    private final LectivoAlternativaMapper mapper;

    @Override
    public List<LectivoAlternativa> findAllByFacultadIdAndLectivoIdAndTipoChequeraIdAndAlternativaId(Integer facultadId,
            Integer lectivoId, Integer tipoChequeraId, Integer alternativaId) {
        return jpaRepository.findAllByFacultadIdAndLectivoIdAndTipoChequeraIdAndAlternativaId(
                facultadId, lectivoId, tipoChequeraId, alternativaId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<LectivoAlternativa> findAllByFacultadIdAndLectivoIdAndTipoChequeraId(Integer facultadId, Integer lectivoId,
            Integer tipoChequeraId) {
        return jpaRepository.findAllByFacultadIdAndLectivoIdAndTipoChequeraId(facultadId, lectivoId, tipoChequeraId)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<LectivoAlternativa> findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoIdAndAlternativaId(
            Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer productoId, Integer alternativaId) {
        return jpaRepository.findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoIdAndAlternativaId(
                facultadId, lectivoId, tipoChequeraId, productoId, alternativaId).map(mapper::toDomain);
    }
}
