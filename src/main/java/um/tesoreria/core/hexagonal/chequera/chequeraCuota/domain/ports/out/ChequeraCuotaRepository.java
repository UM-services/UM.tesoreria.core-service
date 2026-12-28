package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaInconsistencia;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.DeudaData;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.CuotaPeriodo;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ChequeraCuotaRepository {

    DeudaData findDeudaData(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);

    Optional<ChequeraCuota> findCuota1(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);

    List<ChequeraCuota> findAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<ChequeraCuota> findAllByChequeraAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);

    List<ChequeraCuota> findAllByChequeraAlternativaConImporte(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);

    List<ChequeraCuota> findAllByCuotasActivas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Byte baja);

    List<ChequeraCuota> findAllByCuotasPagadas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Byte pagado);

    List<ChequeraCuota> findAllDebidas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, OffsetDateTime referencia);
    List<ChequeraCuota> findAllDebidasByProducto(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Integer productoId, OffsetDateTime referencia);
    List<ChequeraCuota> findAllDebidasByFacultadAndLectivoAndGeografica(Integer facultadId, Integer lectivoId,
                                                                        Integer geograficaId,
                                                                        OffsetDateTime referencia);
    List<ChequeraCuota> findAllDebidasByFacultadAndTipoChequeraAndLectivoAndGeografica(Integer facultadId,
                                                                                       Integer tipoChequeraId,
                                                                                       Integer lectivoId,
                                                                                       Integer geograficaId,
                                                                                       OffsetDateTime referencia);

    List<ChequeraCuota> findAllPendientes(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);

    List<ChequeraCuota> findAllPendientesBaja(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);

    Optional<ChequeraCuota> findByChequeraCuotaId(Long chequeraCuotaId);

    Optional<ChequeraCuota> findByChequeraCuotaIdEscalar(Long chequeraCuotaId);

    List<ChequeraCuota> findAllByIdEscalar(List<Long> chequeraCuotaIds);

    Optional<ChequeraCuota> findByChequeraCuotaIdForUpdate(Long chequeraCuotaId);

    List<ChequeraCuota> findAllPoliticaBySeries(Integer facultadId, Integer tipoChequeraId,
                                                List<Long> chequeraSerieIds, Integer alternativaId);

    Optional<ChequeraCuota> findByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId);

    Optional<ChequeraCuota> findOneActivaImpagaPrevia(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, OffsetDateTime referencia);

    List<ChequeraCuota> saveAll(List<ChequeraCuota> chequeraCuotas);

    ChequeraCuota save(ChequeraCuota chequeraCuota);

    void deleteAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<CuotaPeriodo> findCuotaPeriodosByLectivoId(Integer lectivoId);

    List<ChequeraCuotaDeudaPersona> findCuotasDeudaPersonaByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
            Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds);

    List<ChequeraCuota> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta);

    List<ChequeraCuotaInconsistencia> findAllInconsistenciasResumen(OffsetDateTime desde, OffsetDateTime hasta);

    List<ChequeraCuota> findAllById(List<Long> chequeraCuotaIds);

}
