package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.AlternativaChequeraInput;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.AlternativaLectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.CuotaChequeraInput;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.CuotaLectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.CuotaPendiente;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.DeudaCalculada;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.TotalChequeraInput;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.TotalLectivo;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ChequeraSerieGateway {

    Optional<OffsetDateTime> findBajaFecha(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<Long> findBajaChequeraIds(List<Long> chequeraIds);

    List<CuotaPendiente> findCuotasPendientes(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                              Integer alternativaId);

    DeudaCalculada calcularDeuda(ChequeraSerie chequera);

    List<Integer> findFacultadIdsByUserId(Long userId);

    List<Integer> findGeograficaIdsByUserId(Long userId);

    List<Integer> findClaseChequeraIdsByUserId(Long userId);

    List<Integer> findTipoChequeraIdsByClaseChequeraIds(List<Integer> claseChequeraIds);

    List<Integer> findTipoChequeraIdsByClaseChequera(Integer claseChequeraId);

    Optional<OffsetDateTime> findUltimoEnvio(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<String> findChequeraKeysByCbu(String cbu, Integer debitoTipoId);

    List<String> findChequeraKeysByVisa(String numeroTarjeta, Integer debitoTipoId);

    List<TotalLectivo> findLectivoTotales(Integer facultadId, Integer lectivoId, Integer tipoChequeraId);

    void saveChequeraTotales(List<TotalChequeraInput> totals);

    List<AlternativaLectivo> findLectivoAlternativas(Integer facultadId, Integer lectivoId, Integer tipoChequeraId);

    void saveChequeraAlternativas(List<AlternativaChequeraInput> alternatives);

    List<CuotaLectivo> findLectivoCuotas(Integer facultadId, Integer lectivoId, Integer tipoChequeraId,
                                         Integer alternativaId);

    void saveChequeraCuotas(List<CuotaChequeraInput> cuotas);
}
