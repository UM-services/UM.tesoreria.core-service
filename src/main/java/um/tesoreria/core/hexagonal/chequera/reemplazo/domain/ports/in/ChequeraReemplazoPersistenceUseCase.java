package um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraCuotaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraPagoReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** Puerto público para consumidores que operan sobre las tablas de reemplazo. */
public interface ChequeraReemplazoPersistenceUseCase {
    Optional<ChequeraSerieReemplazo> findSerieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Optional<ChequeraCuotaReemplazo> findCuotaByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                       Integer productoId, Integer alternativaId, Integer cuotaId);

    boolean existsPagoByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                              Integer productoId, Integer alternativaId, Integer cuotaId);

    int nextOrden(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                  Integer productoId, Integer alternativaId, Integer cuotaId);

    ChequeraPagoReemplazo savePago(Long clave, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                   Integer productoId, Integer alternativaId, Integer cuotaId, Integer orden,
                                   Integer mes, Integer anho, OffsetDateTime fecha, OffsetDateTime acreditacion,
                                   BigDecimal importe, String path, String archivo, String observaciones,
                                   Long archivoBancoId, Long archivoBancoIdAcreditacion, Integer verificador,
                                   Integer tipoPagoId);

    List<ChequeraPagoReemplazo> findPagosByArchivo(String archivo);

    List<ChequeraPagoReemplazo> findPagosByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                 Integer productoId, Integer alternativaId, Integer cuotaId);

    List<ChequeraCuotaReemplazo> findCuotasByPeriodo(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                     Integer productoId, Integer cuotaId, int mes, int anho);

    void deletePagosByArchivo(String archivo);

    void updateCuotaPagado(Long clave, Byte pagado);

    void recalculateTotal(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                          Integer productoId, Integer alternativaId);
}
