package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.persistence.entity.LectivoAlternativaEntity;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaLectivoAlternativaRepository extends JpaRepository<LectivoAlternativaEntity, Long> {

    List<LectivoAlternativaEntity> findAllByFacultadIdAndLectivoIdAndTipoChequeraIdAndAlternativaId(Integer facultadId,
            Integer lectivoId, Integer tipoChequeraId, Integer alternativaId);

    List<LectivoAlternativaEntity> findAllByFacultadIdAndLectivoIdAndTipoChequeraId(Integer facultadId, Integer lectivoId,
            Integer tipoChequeraId);

    Optional<LectivoAlternativaEntity> findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoIdAndAlternativaId(
            Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer productoId, Integer alternativaId);

}
