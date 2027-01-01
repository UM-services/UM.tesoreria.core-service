package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoAsiento;

import java.time.OffsetDateTime;
import java.util.List;

public interface ChequeraPagoAsientoRepository {

    List<ChequeraPagoAsiento> findAllByTipoPagoIdAndFecha(Integer tipoPagoId, OffsetDateTime fecha);

    void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
                                                                  Long chequeraSerieId);

    void deleteAllByTipoPagoIdAndFechaGreaterThanEqualAndFechaLessThan(Integer tipoPagoId,
                                                                       OffsetDateTime desde,
                                                                       OffsetDateTime hasta);

    List<ChequeraPagoAsiento> saveAll(List<ChequeraPagoAsiento> asientos);

    void flush();

}
