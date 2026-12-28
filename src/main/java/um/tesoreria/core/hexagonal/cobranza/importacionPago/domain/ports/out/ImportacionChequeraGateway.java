package um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.ports.out;

import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.CuotaImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.PagoImportacion;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.SerieImportacion;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones de chequera (serie, cuota y pago) que necesita la importación de rendiciones.
 */
public interface ImportacionChequeraGateway {

    Optional<SerieImportacion> findSerieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<CuotaImportacion> findCuotasByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Optional<CuotaImportacion> findCuotaByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                 Integer productoId, Integer alternativaId, Integer cuotaId);

    void actualizarImporte1Cuota(Long chequeraCuotaId, BigDecimal importe1);

    List<PagoImportacion> findPagosByArchivo(String archivo);

    void deletePagosByArchivo(String archivo);

    void createPago(PagoImportacion pago);

    void updatePagoAcreditacion(PagoImportacion pago);

    List<PagoImportacion> findPagosByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                           Integer productoId, Integer alternativaId, Integer cuotaId);

    Integer nextOrden(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                      Integer alternativaId, Integer cuotaId);

    void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                    Integer alternativaId, Integer cuotaId);

}
