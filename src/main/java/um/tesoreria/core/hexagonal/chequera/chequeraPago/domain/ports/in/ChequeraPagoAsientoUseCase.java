package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoAsiento;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface ChequeraPagoAsientoUseCase {

    List<ChequeraPagoAsiento> findAllByTipoPagoIdAndFecha(Integer tipoPagoId, OffsetDateTime fecha);

    void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
                                                                  Long chequeraSerieId);

    void deleteAllByFechaAndTipoPago(OffsetDateTime fecha, Integer tipoPagoId);

    List<ChequeraPagoAsiento> saveAll(List<ChequeraPagoAsiento> asientos);

    void flush();

    record Linea(Long chequeraPagoId, Long chequeraPagoReemplazoId, Integer tipoPagoId, OffsetDateTime fecha,
                 Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                 Integer alternativaId, Integer cuotaId, Integer orden, Integer item, BigDecimal cuenta,
                 byte debita, BigDecimal importe) {
    }

    void saveAllLineas(List<Linea> lineas);

}
