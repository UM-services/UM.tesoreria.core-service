package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoPlanilla;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ChequeraPagoRepository {

    List<ChequeraPago> findAllByTipoPagoAndAcreditacion(Integer tipoPagoId, OffsetDateTime fechaAcreditacion);

    /**
     * Pagos del tipo entre {@code fechaInicio} (inclusive) y {@code fechaFin} (exclusivo). El tope
     * exclusivo evita que el redondeo de {@code 23:59:59.999999999} a {@code DATETIME(0)} incluya
     * los pagos de las 00:00 del día siguiente.
     */
    List<ChequeraPago> findAllByTipoPagoAndFechaGreaterThanEqualAndFechaLessThan(Integer tipoPagoId,
                                                                                 OffsetDateTime fechaInicio,
                                                                                 OffsetDateTime fechaFin);

    List<ChequeraPago> findAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Set<String> findCuotaKeysBySeries(Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds);

    boolean existsByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<ChequeraPago> findAllByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                       Integer productoId, Integer alternativaId, Integer cuotaId);

    /** Pendientes de factura en {@code [fechaInicio, fechaFin)}; el tope es exclusivo. */
    List<ChequeraPago> findPendientesFactura(OffsetDateTime fechaInicio, OffsetDateTime fechaFin, Integer tipoPagoThreshold);

    List<ChequeraPago> findAllByFacultadAndTipoChequeraAndLectivo(Integer facultadId, Integer tipoChequeraId, Integer lectivoId);

    List<ChequeraPagoPlanilla> findPlanilla(Integer facultadId, Integer tipoChequeraId, Integer lectivoId,
                                            Integer geograficaId);

    Optional<ChequeraPago> findByChequeraPagoId(Long chequeraPagoId);

    Optional<ChequeraPago> findByIdMercadoPago(String idMercadoPago);

    Optional<ChequeraPago> findTopByCompositeKeyOrderByOrdenDesc(Integer facultadId, Integer tipoChequeraId,
                                                                  Long chequeraSerieId, Integer productoId,
                                                                  Integer alternativaId, Integer cuotaId);

    List<ChequeraPago> findAllByArchivo(String archivo);

    void deleteAllByArchivo(String archivo);

    void deleteById(Long chequeraPagoId);

    void deleteAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    ChequeraPago save(ChequeraPago chequeraPago);

    List<ChequeraPago> saveAll(List<ChequeraPago> chequeraPagos);

}
