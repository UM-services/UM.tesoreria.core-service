package um.tesoreria.core.hexagonal.academico.curso.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.academico.curso.infrastructure.persistence.entity.CursoEntity;
import java.util.Optional;

@Repository
public interface JpaCursoRepository extends JpaRepository<CursoEntity, Integer> {

    Optional<CursoEntity> findByCursoId(Integer cursoId);

    Optional<CursoEntity> findTopByClaseChequeraId(Integer claseChequeraId);

}
