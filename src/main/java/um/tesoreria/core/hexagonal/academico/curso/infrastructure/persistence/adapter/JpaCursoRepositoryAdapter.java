package um.tesoreria.core.hexagonal.academico.curso.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import um.tesoreria.core.hexagonal.academico.curso.domain.ports.out.CursoRepository;
import um.tesoreria.core.hexagonal.academico.curso.infrastructure.persistence.mapper.CursoMapper;
import um.tesoreria.core.hexagonal.academico.curso.infrastructure.persistence.repository.JpaCursoRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaCursoRepositoryAdapter implements CursoRepository {

    private final JpaCursoRepository jpaRepository;
    private final CursoMapper mapper;

    @Override
    public List<Curso> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<Curso> findByCursoId(Integer cursoId) {
        return jpaRepository.findByCursoId(cursoId).map(mapper::toDomain);
    }

    @Override
    public Optional<Curso> findTopByClaseChequeraId(Integer claseChequeraId) {
        return jpaRepository.findTopByClaseChequeraId(claseChequeraId).map(mapper::toDomain);
    }
}
