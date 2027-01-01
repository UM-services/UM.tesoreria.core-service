package um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.entity.ChequeraImpresionDetalleEntity;
import java.util.Collection;
import java.util.List;

@Repository
public interface JpaChequeraImpresionDetalleRepository extends JpaRepository<ChequeraImpresionDetalleEntity, Long> {

    List<ChequeraImpresionDetalleEntity> findAllByChequeraImpresionCabeceraId(Long chequeraImpresionCabeceraId);

    List<ChequeraImpresionDetalleEntity> findAllByChequeraImpresionCabeceraIdIn(Collection<Long> chequeraImpresionCabeceraIds);

    void deleteAllByChequeraImpresionCabeceraIdIn(Collection<Long> chequeraImpresionCabeceraIds);

}
