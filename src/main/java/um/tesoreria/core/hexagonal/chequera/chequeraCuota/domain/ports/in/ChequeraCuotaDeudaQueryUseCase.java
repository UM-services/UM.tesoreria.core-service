package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface ChequeraCuotaDeudaQueryUseCase {

    List<ChequeraCuotaDeuda> findAllByRango(OffsetDateTime desde, OffsetDateTime hasta);

    List<ChequeraCuotaDeuda> findAllByRango(OffsetDateTime desde, OffsetDateTime hasta, Boolean reduced,
                                             Integer page, Integer size);

    List<ChequeraCuotaDeuda> findAllByGrupoRango(Integer grupo, OffsetDateTime desde, OffsetDateTime hasta);

    List<ChequeraCuotaDeuda> findAllMacroByRango(OffsetDateTime desde, OffsetDateTime hasta);

    List<ChequeraCuotaDeuda> findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
            Integer geograficaId, Integer mes, Integer anho, Byte baja, Byte pagado, BigDecimal importe);

    List<ChequeraCuotaDeuda> findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Integer mes, Integer anho, Byte baja, Byte pagado,
            OffsetDateTime vencimiento, BigDecimal importe);

    List<ChequeraCuotaDeuda> findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Byte baja, Byte pagado, OffsetDateTime vencimiento,
            BigDecimal importe);

}
