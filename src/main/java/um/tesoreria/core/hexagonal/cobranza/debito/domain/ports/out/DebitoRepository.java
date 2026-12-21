package um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.out;

import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DebitoRepository {

    List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndDebitoTipoId(Integer facultadId,
                                                                                      Integer tipoChequeraId,
                                                                                      Long chequeraSerieId,
                                                                                      Integer debitoTipoId);

    List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId,
                                                                       Integer tipoChequeraId,
                                                                       Long chequeraSerieId);

    List<Debito> findAllByFechaEnvioAndDebitoTipoId(OffsetDateTime fechaEnvio, Integer debitoTipoId);

    List<Debito> findAllByFechaVencimientoBetweenAndFechaBajaAndFechaEnvioAndDebitoTipoId(OffsetDateTime desde,
                                                                                          OffsetDateTime hasta,
                                                                                          OffsetDateTime fechaBaja,
                                                                                          OffsetDateTime fechaEnvio,
                                                                                          Integer debitoTipoId);

    List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndFechaEnvioNotNullAndDebitoTipoId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId, Integer debitoTipoId);

    List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndFechaVencimientoGreaterThanEqualAndFechaBajaIsNullAndFechaEnvioIsNull(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, OffsetDateTime fechaVencimiento);

    List<Debito> findAllByFechaVencimientoBetweenAndFechaEnvioIsNullAndFechaBajaIsNullAndCbuLikeAndDebitoTipoId(
            OffsetDateTime desde, OffsetDateTime hasta, String cbu, Integer debitoTipoId);

    List<Debito> findAllByFechaVencimientoBetweenAndFechaEnvioIsNullAndFechaBajaIsNullAndCbuNotLikeAndDebitoTipoId(
            OffsetDateTime desde, OffsetDateTime hasta, String cbu, Integer debitoTipoId);

    List<Debito> findAllByFechaEnvioAndCbuLikeAndDebitoTipoId(OffsetDateTime fechaEnvio, String cbu,
                                                               Integer debitoTipoId);

    List<Debito> findAllByFechaEnvioAndCbuNotLikeAndDebitoTipoId(OffsetDateTime fechaEnvio, String cbu,
                                                                  Integer debitoTipoId);

    List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndDebitoTipoId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId,
            Integer debitoTipoId);

    List<Debito> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId, Integer cuotaId);

    List<Debito> findAllByCbuAndDebitoTipoId(String cbu, Integer debitoTipoId);

    List<Debito> findAllByNumeroTarjetaAndDebitoTipoId(String numeroTarjeta, Integer debitoTipoId);

    Optional<Debito> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaIdAndDebitoTipoId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId, Integer cuotaId, Integer debitoTipoId);

    Optional<Debito> findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdOrderByFechaVencimientoDesc(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);

    Optional<Debito> findTop1ByCbuStartingWithAndCbuEndingWithAndFechaBajaIsNullOrderByDebitoIdDesc(String cbu1,
                                                                                                   String cbu2);

    Optional<Debito> findByDebitoId(Long debitoId);

    List<Debito> findAllByArchivoBancoIdIn(Collection<Long> archivoBancoIds);

    Debito save(Debito debito);

    List<Debito> saveAll(List<Debito> debitos);
}
