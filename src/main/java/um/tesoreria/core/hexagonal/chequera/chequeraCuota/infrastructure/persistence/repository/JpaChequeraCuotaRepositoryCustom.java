package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import org.springframework.data.domain.Sort;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaSerieClave;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.CuotaPeriodo;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface JpaChequeraCuotaRepositoryCustom {

    List<CuotaPeriodo> findCuotaPeriodosByClaves(List<ChequeraCuotaSerieClave> claves);

    List<ChequeraCuotaDeudaPersona> findCuotasDeudaPersonaByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
            Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds);

    List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Sort sort);

    List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndImporte1GreaterThan(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Byte baja,
            BigDecimal importe1, Sort sort);

    List<ChequeraCuotaEntity> findAllByFacultadIdAndSeriesAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, List<ChequeraCuotaSerieClave> claves, Byte baja, Byte pagado,
            OffsetDateTime referencia, BigDecimal importe1);

    List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndSeriesAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer tipoChequeraId, List<ChequeraCuotaSerieClave> claves, Byte baja, Byte pagado,
            OffsetDateTime referencia, BigDecimal importe1);
}
