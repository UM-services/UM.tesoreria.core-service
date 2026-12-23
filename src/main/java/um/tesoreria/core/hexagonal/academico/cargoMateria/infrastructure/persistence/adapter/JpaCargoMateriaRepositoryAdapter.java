package um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.model.CargoMateria;
import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.ports.out.CargoMateriaRepository;
import um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.persistence.mapper.CargoMateriaMapper;
import um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.persistence.repository.JpaCargoMateriaRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaCargoMateriaRepositoryAdapter implements CargoMateriaRepository {

    private final JpaCargoMateriaRepository jpaRepository;
    private final CargoMateriaMapper mapper;

    @Override
    public List<CargoMateria> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<CargoMateria> findById(Integer cargomateriaId) {
        return jpaRepository.findById(cargomateriaId).map(mapper::toDomain);
    }
}
