package um.tesoreria.core.hexagonal.build.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.build.infrastructure.persistence.entity.BuildEntity;

@Repository
public interface JpaBuildRepository extends JpaRepository<BuildEntity, Long> {

    Optional<BuildEntity> findTopByOrderByBuildDesc();

}
