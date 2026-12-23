package um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.*;

import java.math.BigDecimal;
import java.util.Collection;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ChequeraReemplazoRepository {
    Optional<ChequeraSerieReemplazo> findSerieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    Optional<ChequeraSerieReemplazo> findSerieById(Long chequeraReemplazoId);
    List<ChequeraSerieReemplazo> findSeriesByPersonaIdAndDocumentoIdAndLectivoId(BigDecimal personaId, Integer documentoId, Integer lectivoId);
    ChequeraSerieReemplazo saveSerie(ChequeraSerieReemplazo serie);
    void deleteSerieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Optional<ChequeraCuotaReemplazo> findCuotaByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                       Integer productoId, Integer alternativaId, Integer cuotaId);
    List<ChequeraCuotaReemplazo> findCuotasByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                     Integer alternativaId);
    List<ChequeraCuotaReemplazo> findCuotasByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    List<ChequeraCuotaReemplazo> findCuotasByPeriodo(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                     Integer productoId, Integer cuotaId, int mes, int anho);
    ChequeraCuotaReemplazo saveCuota(ChequeraCuotaReemplazo cuota);
    void updateCuotaPagado(Long clave, byte pagado);
    void deleteCuotasByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Optional<ChequeraPagoReemplazo> findPagoById(Long chequeraPagoReemplazoId);
    Optional<ChequeraPagoReemplazo> findTopPagoByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                       Integer productoId, Integer alternativaId, Integer cuotaId);
    List<ChequeraPagoReemplazo> findPagosByArchivo(String archivo);
    List<ChequeraPagoReemplazo> findPagosByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                 Integer productoId, Integer alternativaId, Integer cuotaId);
    List<ChequeraPagoReemplazo> findPagosByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    List<ChequeraPagoReemplazo> findPagosByTipoPagoAndAcreditacion(Integer tipoPagoId, OffsetDateTime fecha);
    ChequeraPagoReemplazo savePago(ChequeraPagoReemplazo pago);
    void deletePagosByArchivo(String archivo);
    void deletePagosByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    boolean existsPagoByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                              Integer productoId, Integer alternativaId, Integer cuotaId);

    List<ChequeraTotalReemplazo> findTotalesByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    Optional<ChequeraTotalReemplazo> findTotalByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId);
    ChequeraTotalReemplazo saveTotal(ChequeraTotalReemplazo total);
    void deleteTotalesByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    void recalculateTotal(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId);

    List<ChequeraAlternativaReemplazo> findAlternativasByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    ChequeraAlternativaReemplazo saveAlternativa(ChequeraAlternativaReemplazo alternativa);
    void deleteAlternativasByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    List<ChequeraSerieReemplazo> findSeriesByClaves(Collection<Integer> facultadIds,
                                                    Collection<Integer> tipoChequeraIds,
                                                    Collection<Long> chequeraSerieIds);
}
