package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import org.springframework.data.domain.Pageable;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaSerieClave;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface JpaChequeraCuotaDeudaRepositoryCustom {

    List<ChequeraCuotaDeuda> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta,
                                                         Pageable pageable);

    List<ChequeraCuotaDeuda> findAllByVencimiento1BetweenAndFacultadIdIn(OffsetDateTime desde, OffsetDateTime hasta,
                                                                         List<Integer> facultadIds,
                                                                         Pageable pageable);

    List<ChequeraCuotaDeuda> findAllByVencimiento1BetweenAndChequeraIdIn(OffsetDateTime desde, OffsetDateTime hasta,
                                                                         Pageable pageable, List<Long> chequeraIds);

    List<ChequeraCuotaDeuda> findAllByTipoChequeraIdInAndVencimiento1Between(List<Integer> tipoChequeraIds,
                                                                             OffsetDateTime desde,
                                                                             OffsetDateTime hasta);

    List<ChequeraCuotaDeuda> findAllByFacultadIdAndSeriesAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, List<ChequeraCuotaSerieClave> claves, Integer mes, Integer anho, Byte baja,
            Byte pagado, OffsetDateTime vencimiento, BigDecimal importe);

    List<ChequeraCuotaDeuda> findAllByFacultadIdAndSeriesAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, List<ChequeraCuotaSerieClave> claves, Byte baja, Byte pagado,
            OffsetDateTime vencimiento, BigDecimal importe);

    List<ChequeraCuotaDeuda> findAllBySeriesAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
            List<ChequeraCuotaSerieClave> claves, Integer mes, Integer anho, Byte baja, Byte pagado,
            BigDecimal importe);

}
