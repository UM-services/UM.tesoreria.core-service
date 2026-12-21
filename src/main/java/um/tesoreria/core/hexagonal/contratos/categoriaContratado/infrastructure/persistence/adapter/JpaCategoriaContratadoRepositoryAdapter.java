package um.tesoreria.core.hexagonal.contratos.categoriaContratado.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.out.CategoriaContratadoRepository;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.infrastructure.persistence.mapper.CategoriaContratadoMapper;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.infrastructure.persistence.repository.JpaCategoriaContratadoRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaCategoriaContratadoRepositoryAdapter implements CategoriaContratadoRepository {

    private final JpaCategoriaContratadoRepository jpaRepository;
    private final CategoriaContratadoMapper mapper;

    @Override
    public List<CategoriaContratado> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<CategoriaContratado> findById(Integer categoriaId) {
        return jpaRepository.findById(categoriaId).map(mapper::toDomain);
    }

    @Override
    public CategoriaContratado save(CategoriaContratado categoria) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(categoria)));
    }

    @Override
    public void deleteById(Integer categoriaId) {
        jpaRepository.deleteById(categoriaId);
    }
}
