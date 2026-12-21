package um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.entity.ChequeraImpresionCabeceraEntity;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaChequeraImpresionCabeceraRepository extends JpaRepository<ChequeraImpresionCabeceraEntity, Long> {

    Optional<ChequeraImpresionCabeceraEntity> findFirstByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByChequeraImpresionCabeceraIdDesc(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<ChequeraImpresionCabeceraEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByChequeraImpresionCabeceraIdDesc(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void deleteAllByChequeraImpresionCabeceraIdIn(Collection<Long> chequeraImpresionCabeceraIds);

}
