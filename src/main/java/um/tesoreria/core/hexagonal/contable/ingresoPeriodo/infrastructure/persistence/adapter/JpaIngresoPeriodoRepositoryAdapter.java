package um.tesoreria.core.hexagonal.contable.ingresoPeriodo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.model.IngresoPeriodo;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.ports.out.IngresoPeriodoRepository;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.infrastructure.persistence.mapper.IngresoPeriodoMapper;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.infrastructure.persistence.repository.JpaIngresoPeriodoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaIngresoPeriodoRepositoryAdapter implements IngresoPeriodoRepository {

    private final JpaIngresoPeriodoRepository jpaRepository;
    private final IngresoPeriodoMapper mapper;

    @Override
    public List<IngresoPeriodo> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return jpaRepository.findAllByAnhoAndMesOrderByFacultadIdAscGeograficaIdAscTipopagoIdAsc(anho, mes)
                .stream().map(mapper::toDomain).toList();
    }
}
