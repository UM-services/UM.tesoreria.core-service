package um.tesoreria.core.hexagonal.modulo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;
import um.tesoreria.core.hexagonal.modulo.domain.ports.out.ModuloRepository;
import um.tesoreria.core.hexagonal.modulo.infrastructure.persistence.mapper.ModuloMapper;
import um.tesoreria.core.hexagonal.modulo.infrastructure.persistence.repository.JpaModuloRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaModuloRepositoryAdapter implements ModuloRepository {

    private final JpaModuloRepository jpaRepository;
    private final ModuloMapper mapper;

    @Override
    public List<Modulo> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<Modulo> findById(Integer moduloId) {
        return jpaRepository.findById(moduloId).map(mapper::toDomain);
    }

    @Override
    public Modulo save(Modulo modulo) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(modulo)));
    }

    @Override
    public void deleteById(Integer moduloId) {
        jpaRepository.deleteById(moduloId);
    }
}
