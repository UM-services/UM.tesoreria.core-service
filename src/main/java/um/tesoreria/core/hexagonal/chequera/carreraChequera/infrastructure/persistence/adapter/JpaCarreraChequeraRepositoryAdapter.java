package um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.out.CarreraChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.persistence.mapper.CarreraChequeraMapper;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.persistence.repository.JpaCarreraChequeraRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaCarreraChequeraRepositoryAdapter implements CarreraChequeraRepository {

    private final JpaCarreraChequeraRepository jpaRepository;
    private final CarreraChequeraMapper mapper;

    @Override
    public List<CarreraChequera> findAllByFacultadIdAndLectivoIdAndGeograficaIdAndClaseChequeraIdAndCurso(Integer facultadId,
            Integer lectivoId, Integer geograficaId, Integer claseChequeraId, Integer curso) {
        return jpaRepository.findAllByFacultadIdAndLectivoIdAndGeograficaIdAndClaseChequeraIdAndCurso(
                facultadId, lectivoId, geograficaId, claseChequeraId, curso)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<CarreraChequera> findByCarreraChequeraId(Long carreraChequeraId) {
        return jpaRepository.findByCarreraChequeraId(carreraChequeraId).map(mapper::toDomain);
    }

    @Override
    public Optional<CarreraChequera> findByFacultadIdAndLectivoIdAndPlanIdAndCarreraIdAndClaseChequeraIdAndCursoAndGeograficaId(
            Integer facultadId, Integer lectivoId, Integer planId, Integer carreraId, Integer claseChequeraId,
            Integer curso, Integer geograficaId) {
        return jpaRepository.findByFacultadIdAndLectivoIdAndPlanIdAndCarreraIdAndClaseChequeraIdAndCursoAndGeograficaId(
                facultadId, lectivoId, planId, carreraId, claseChequeraId, curso, geograficaId).map(mapper::toDomain);
    }

    @Override
    public CarreraChequera save(CarreraChequera carreraChequera) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(carreraChequera)));
    }
}
