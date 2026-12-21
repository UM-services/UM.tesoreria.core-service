package um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.persistence.entity.LectivoTotalEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaLectivoTotalRepository extends JpaRepository<LectivoTotalEntity, Long> {

    List<LectivoTotalEntity> findAllByFacultadId(Integer facultadId);

    List<LectivoTotalEntity> findAllByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId);

    List<LectivoTotalEntity> findAllByFacultadIdAndLectivoIdAndTipoChequeraId(Integer facultadId, Integer lectivoId,
                                                                              Integer tipoChequeraId);

    Optional<LectivoTotalEntity> findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoId(Integer facultadId,
                                                                                             Integer lectivoId,
                                                                                             Integer tipoChequeraId,
                                                                                             Integer productoId);

}
