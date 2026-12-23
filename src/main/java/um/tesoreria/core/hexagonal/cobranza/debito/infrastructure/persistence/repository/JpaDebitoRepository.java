package um.tesoreria.core.hexagonal.cobranza.debito.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.cobranza.debito.infrastructure.persistence.entity.DebitoEntity;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaDebitoRepository extends JpaRepository<DebitoEntity, Long> {

    List<DebitoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndDebitoTipoIdOrderByProductoIdAscAlternativaIdAscCuotaIdAsc(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer debitoTipoId);

    List<DebitoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByProductoIdAscAlternativaIdAscCuotaIdAsc(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<DebitoEntity> findAllByFechaEnvioAndDebitoTipoId(OffsetDateTime fechaEnvio, Integer debitoTipoId);

    List<DebitoEntity> findAllByFechaVencimientoBetweenAndFechaBajaAndFechaEnvioAndDebitoTipoId(OffsetDateTime desde,
                                                                                               OffsetDateTime hasta,
                                                                                               OffsetDateTime fechaBaja,
                                                                                               OffsetDateTime fechaEnvio,
                                                                                               Integer debitoTipoId);

    List<DebitoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndFechaEnvioNotNullAndDebitoTipoId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId, Integer debitoTipoId);

    List<DebitoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndFechaVencimientoGreaterThanEqualAndFechaBajaIsNullAndFechaEnvioIsNull(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, OffsetDateTime fechaVencimiento);

    List<DebitoEntity> findAllByFechaVencimientoBetweenAndFechaEnvioIsNullAndFechaBajaIsNullAndCbuLikeAndDebitoTipoId(
            OffsetDateTime desde, OffsetDateTime hasta, String cbu, Integer debitoTipoId);

    List<DebitoEntity> findAllByFechaVencimientoBetweenAndFechaEnvioIsNullAndFechaBajaIsNullAndCbuNotLikeAndDebitoTipoId(
            OffsetDateTime desde, OffsetDateTime hasta, String cbu, Integer debitoTipoId);

    List<DebitoEntity> findAllByFechaEnvioAndCbuLikeAndDebitoTipoId(OffsetDateTime fechaEnvio, String cbu,
                                                                    Integer debitoTipoId);

    List<DebitoEntity> findAllByFechaEnvioAndCbuNotLikeAndDebitoTipoId(OffsetDateTime fechaEnvio, String cbu,
                                                                       Integer debitoTipoId);

    List<DebitoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndDebitoTipoId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId,
            Integer debitoTipoId);

    List<DebitoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId, Integer cuotaId);

    List<DebitoEntity> findAllByCbuAndDebitoTipoId(String cbu, Integer debitoTipoId);

    List<DebitoEntity> findAllByNumeroTarjetaAndDebitoTipoId(String numeroTarjeta, Integer debitoTipoId);

    Optional<DebitoEntity> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaIdAndDebitoTipoId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
            Integer alternativaId, Integer cuotaId, Integer debitoTipoId);

    Optional<DebitoEntity> findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdOrderByFechaVencimientoDesc(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);

    Optional<DebitoEntity> findTop1ByCbuStartingWithAndCbuEndingWithAndFechaBajaIsNullOrderByDebitoIdDesc(String cbu1,
                                                                                                          String cbu2);

    Optional<DebitoEntity> findByDebitoId(Long debitoId);

    List<DebitoEntity> findAllByArchivoBancoIdIn(Collection<Long> archivoBancoIds);
}
