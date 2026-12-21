package um.tesoreria.core.hexagonal.consultas.domain.ports.out;

import um.tesoreria.core.hexagonal.consultas.domain.model.CuotaDeudaConsulta;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface CuotaDeudaConsultaRepository {

    List<CuotaDeudaConsulta> findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
            Integer geograficaId, Integer mes, Integer anho, Byte baja, Byte pagado, BigDecimal importe);

    List<CuotaDeudaConsulta> findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Integer mes, Integer anho, Byte baja, Byte pagado,
            OffsetDateTime vencimiento, BigDecimal importe);

    List<CuotaDeudaConsulta> findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Byte baja, Byte pagado, OffsetDateTime vencimiento,
            BigDecimal importe);

}
