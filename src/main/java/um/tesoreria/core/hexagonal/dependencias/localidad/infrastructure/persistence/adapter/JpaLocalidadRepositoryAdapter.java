package um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out.LocalidadRepository;
import um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.persistence.mapper.LocalidadMapper;
import um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.persistence.repository.JpaLocalidadRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaLocalidadRepositoryAdapter implements LocalidadRepository {

    private final JpaLocalidadRepository jpaRepository;
    private final LocalidadMapper mapper;

    @Override
    public List<Localidad> findAllByFacultadIdAndProvinciaId(Integer facultadId, Integer provinciaId) {
        return jpaRepository.findAllByFacultadIdAndProvinciaId(facultadId, provinciaId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Localidad> findByFacultadIdAndProvinciaIdAndLocalidadId(Integer facultadId, Integer provinciaId,
                                                                            Integer localidadId) {
        return jpaRepository.findByFacultadIdAndProvinciaIdAndLocalidadId(facultadId, provinciaId, localidadId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Localidad> findByFacultadIdAndProvinciaIdAndNombre(Integer facultadId, Integer provinciaId,
                                                                       String nombre) {
        return jpaRepository.findByFacultadIdAndProvinciaIdAndNombre(facultadId, provinciaId, nombre)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Localidad> findTopByFacultadIdAndProvinciaId(Integer facultadId, Integer provinciaId) {
        return jpaRepository.findTopByFacultadIdAndProvinciaId(facultadId, provinciaId)
                .map(mapper::toDomain);
    }

    @Override
    public Localidad save(Localidad localidad) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(localidad)));
    }
}
