package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.out.CoeficienteInflacionRepository;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.persistence.mapper.CoeficienteInflacionMapper;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.persistence.repository.JpaCoeficienteInflacionRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaCoeficienteInflacionRepositoryAdapter implements CoeficienteInflacionRepository {

    private final JpaCoeficienteInflacionRepository jpaRepository;
    private final CoeficienteInflacionMapper mapper;

    @Override
    public List<CoeficienteInflacion> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<CoeficienteInflacion> findByAnhoAndMes(Integer anho, Integer mes) {
        return jpaRepository.findByAnhoAndMes(anho, mes).map(mapper::toDomain);
    }

    @Override
    public Optional<CoeficienteInflacion> findById(Long coeficienteInflacionId) {
        return jpaRepository.findById(coeficienteInflacionId).map(mapper::toDomain);
    }

    @Override
    public CoeficienteInflacion save(CoeficienteInflacion coeficienteInflacion) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(coeficienteInflacion)));
    }

}
