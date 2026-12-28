package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface SaveAllChequeraCuotasUseCase {
    List<ChequeraCuota> saveAll(List<ChequeraCuota> chequeraCuotas);

    record NuevaChequeraCuota(Long chequeraId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                              Integer productoId, Integer alternativaId, Integer cuotaId, Integer mes, Integer anho,
                              Integer arancelTipoId, OffsetDateTime vencimiento1, BigDecimal importe1,
                              BigDecimal importe1Original, OffsetDateTime vencimiento2, BigDecimal importe2,
                              BigDecimal importe2Original, OffsetDateTime vencimiento3, BigDecimal importe3,
                              BigDecimal importe3Original, String codigoBarras, String i2Of5, Byte pagado,
                              Byte baja, Byte manual, Byte compensada, Integer tramoId) {
    }

    List<ChequeraCuota> saveAllCalculandoCodigoBarras(List<NuevaChequeraCuota> cuotas);

    /** Alta o actualización de cuotas conservando el id cuando la cuota ya existe. */
    List<ChequeraCuota> saveAllEmision(List<CuotaEmision> cuotas);

    record CuotaEmision(Long chequeraCuotaId, Long chequeraId, Integer facultadId, Integer tipoChequeraId,
                        Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId,
                        Integer mes, Integer anho, Integer arancelTipoId, OffsetDateTime vencimiento1,
                        BigDecimal importe1, BigDecimal importe1Original, OffsetDateTime vencimiento2,
                        BigDecimal importe2, BigDecimal importe2Original, OffsetDateTime vencimiento3,
                        BigDecimal importe3, BigDecimal importe3Original, String codigoBarras, String i2Of5,
                        Byte pagado, Byte baja, Byte manual, Byte compensada, Integer tramoId) {
    }
}
