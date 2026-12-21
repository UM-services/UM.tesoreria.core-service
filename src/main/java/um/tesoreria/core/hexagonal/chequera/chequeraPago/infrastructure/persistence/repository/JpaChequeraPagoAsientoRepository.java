package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoAsientoEntity;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface JpaChequeraPagoAsientoRepository extends JpaRepository<ChequeraPagoAsientoEntity, Long> {

    List<ChequeraPagoAsientoEntity> findAllByTipoPagoIdAndFecha(Integer tipoPagoId, OffsetDateTime fecha);

    void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
                                                                   Long chequeraSerieId);

    void deleteAllByTipoPagoIdAndFechaGreaterThanEqualAndFechaLessThan(Integer tipoPagoId,
                                                                        OffsetDateTime desde,
                                                                        OffsetDateTime hasta);

}
