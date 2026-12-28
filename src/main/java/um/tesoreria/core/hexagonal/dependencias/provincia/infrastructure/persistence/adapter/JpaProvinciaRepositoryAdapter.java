package um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaRepository;
import um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.persistence.mapper.ProvinciaMapper;
import um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.persistence.repository.JpaProvinciaRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaProvinciaRepositoryAdapter implements ProvinciaRepository {

    private final JpaProvinciaRepository jpaRepository;
    private final ProvinciaMapper mapper;

    @Override
    public List<Provincia> findAllByFacultadId(Integer facultadId) {
        return jpaRepository.findAllByFacultadId(facultadId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Provincia> findByUniqueId(Long uniqueId) {
        return jpaRepository.findByUniqueId(uniqueId).map(mapper::toDomain);
    }

    @Override
    public Optional<Provincia> findByFacultadIdAndProvinciaId(Integer facultadId, Integer provinciaId) {
        return jpaRepository.findByFacultadIdAndProvinciaId(facultadId, provinciaId).map(mapper::toDomain);
    }

    @Override
    public Optional<Provincia> findByFacultadIdAndNombre(Integer facultadId, String nombre) {
        return jpaRepository.findByFacultadIdAndNombre(facultadId, nombre).map(mapper::toDomain);
    }

    @Override
    public Optional<Provincia> findTopByFacultadId(Integer facultadId) {
        return jpaRepository.findTopByFacultadId(facultadId).map(mapper::toDomain);
    }

    @Override
    public Provincia save(Provincia provincia) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(provincia)));
    }
}
