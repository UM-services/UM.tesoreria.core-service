/**
 *
 */
package um.tesoreria.core.repository.view;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.kotlin.model.view.ChequeraCuotaDeuda;

/**
 * @author daniel
 */
@Repository
public interface ChequeraCuotaDeudaRepository extends JpaRepository<ChequeraCuotaDeuda, Long> {

    List<ChequeraCuotaDeuda> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta,
                                                          Pageable pageable);

    List<ChequeraCuotaDeuda> findAllByVencimiento1BetweenAndFacultadIdIn(OffsetDateTime offsetDateTime, OffsetDateTime offsetDateTime1, List<Integer> facultadIds, Pageable pageable);

    List<ChequeraCuotaDeuda> findAllByVencimiento1BetweenAndChequeraIdIn(OffsetDateTime offsetDateTime, OffsetDateTime offsetDateTime1, Pageable pageable, List<Long> chequeraIds);

    List<ChequeraCuotaDeuda> findAllByTipoChequeraIdInAndVencimiento1Between(List<Integer> tipoChequeraIds, OffsetDateTime desde, OffsetDateTime hasta);

    @EntityGraph(attributePaths = {
            "chequeraSerie",
            "chequeraSerie.facultad",
            "chequeraSerie.persona",
            "chequeraSerie.tipoChequera",
            "chequeraSerie.lectivo",
            "chequeraSerie.geografica"
    })
    List<ChequeraCuotaDeuda> findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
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
    List<ChequeraCuotaDeuda> findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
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
    List<ChequeraCuotaDeuda> findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
            Integer geograficaId, Integer mes, Integer anho, Byte baja, Byte pagado, BigDecimal importe);

}
