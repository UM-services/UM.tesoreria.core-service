package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface JpaChequeraCuotaDeudaRepository extends JpaRepository<ChequeraCuotaEntity, Long> {

    List<ChequeraCuotaEntity> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta,
                                                           Pageable pageable);

    List<ChequeraCuotaEntity> findAllByVencimiento1BetweenAndFacultadIdIn(OffsetDateTime desde, OffsetDateTime hasta,
                                                                          List<Integer> facultadIds, Pageable pageable);

    List<ChequeraCuotaEntity> findAllByVencimiento1BetweenAndChequeraIdIn(OffsetDateTime desde, OffsetDateTime hasta,
                                                                          Pageable pageable, List<Long> chequeraIds);

    List<ChequeraCuotaEntity> findAllByTipoChequeraIdInAndVencimiento1Between(List<Integer> tipoChequeraIds,
                                                                              OffsetDateTime desde,
                                                                              OffsetDateTime hasta);

    @EntityGraph(attributePaths = {
            "chequeraSerie",
            "chequeraSerie.facultad",
            "chequeraSerie.persona",
            "chequeraSerie.tipoChequera",
            "chequeraSerie.lectivo",
            "chequeraSerie.geografica"
    })
    List<ChequeraCuotaEntity> findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Integer mes, Integer anho, Byte baja, Byte pagado,
            OffsetDateTime vencimiento, BigDecimal importe);

    @EntityGraph(attributePaths = {
            "chequeraSerie",
            "chequeraSerie.facultad",
            "chequeraSerie.persona",
            "chequeraSerie.tipoChequera",
            "chequeraSerie.lectivo",
            "chequeraSerie.geografica"
    })
    List<ChequeraCuotaEntity> findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Byte baja, Byte pagado, OffsetDateTime vencimiento,
            BigDecimal importe);

    @EntityGraph(attributePaths = {
            "chequeraSerie",
            "chequeraSerie.facultad",
            "chequeraSerie.persona",
            "chequeraSerie.tipoChequera",
            "chequeraSerie.lectivo",
            "chequeraSerie.geografica"
    })
    List<ChequeraCuotaEntity> findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
            Integer geograficaId, Integer mes, Integer anho, Byte baja, Byte pagado, BigDecimal importe);

}
