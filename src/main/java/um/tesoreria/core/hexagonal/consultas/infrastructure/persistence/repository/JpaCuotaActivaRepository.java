package um.tesoreria.core.hexagonal.consultas.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.consultas.infrastructure.persistence.entity.CuotaActivaEntity;
import um.tesoreria.core.hexagonal.consultas.infrastructure.persistence.entity.CuotaActivaPk;

import java.util.List;

@Repository
public interface JpaCuotaActivaRepository extends JpaRepository<CuotaActivaEntity, CuotaActivaPk> {

    List<CuotaActivaEntity> findAllByMesAndAnho(Integer mes, Integer anho);

}
