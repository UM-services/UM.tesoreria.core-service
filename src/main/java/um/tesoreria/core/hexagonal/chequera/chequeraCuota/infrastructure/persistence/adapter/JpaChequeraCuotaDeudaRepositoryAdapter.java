package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaDeudaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaReferenciaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository.JpaChequeraCuotaDeudaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaChequeraCuotaDeudaRepositoryAdapter implements ChequeraCuotaDeudaRepository {

    private final JpaChequeraCuotaDeudaRepository jpaRepository;
    private final ChequeraCuotaReferenciaGateway referenciaGateway;
    private final ChequeraCuotaDeudaEnricher enricher;

    @Override
    public List<ChequeraCuotaDeuda> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta,
                                                                 Integer page, Integer size) {
        return enrich(jpaRepository.findAllByVencimiento1Between(desde, hasta, pageable(page, size)));
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByVencimiento1BetweenAndFacultadIdIn(OffsetDateTime desde,
                                                                                 OffsetDateTime hasta,
                                                                                 List<Integer> facultadIds,
                                                                                 Integer page, Integer size) {
        return enrich(jpaRepository.findAllByVencimiento1BetweenAndFacultadIdIn(desde, hasta, facultadIds,
                pageable(page, size)));
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByVencimiento1BetweenAndChequeraIdIn(OffsetDateTime desde,
                                                                                 OffsetDateTime hasta,
                                                                                 Integer page, Integer size,
                                                                                 List<Long> chequeraIds) {
        return enrich(jpaRepository.findAllByVencimiento1BetweenAndChequeraIdIn(desde, hasta, pageable(page, size),
                chequeraIds));
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByTipoChequeraIdInAndVencimiento1Between(List<Integer> tipoChequeraIds,
                                                                                    OffsetDateTime desde,
                                                                                    OffsetDateTime hasta) {
        return enrich(jpaRepository.findAllByTipoChequeraIdInAndVencimiento1Between(tipoChequeraIds, desde, hasta));
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Integer mes, Integer anho, Byte baja, Byte pagado,
            OffsetDateTime vencimiento, BigDecimal importe) {
        var claves = referenciaGateway.findClavesByFacultadLectivo(facultadId, lectivoId);
        return enrich(jpaRepository
                .findAllByFacultadIdAndSeriesAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, claves, mes, anho, baja, pagado, vencimiento, importe));
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Byte baja, Byte pagado, OffsetDateTime vencimiento,
            BigDecimal importe) {
        var claves = referenciaGateway.findClavesByFacultadLectivo(facultadId, lectivoId);
        return enrich(jpaRepository
                .findAllByFacultadIdAndSeriesAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, claves, baja, pagado, vencimiento, importe));
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
            Integer geograficaId, Integer mes, Integer anho, Byte baja, Byte pagado, BigDecimal importe) {
        var claves = referenciaGateway.findClavesByGeografica(geograficaId);
        return enrich(jpaRepository
                .findAllBySeriesAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                        claves, mes, anho, baja, pagado, importe));
    }

    private List<ChequeraCuotaDeuda> enrich(List<ChequeraCuotaDeuda> filas) {
        return enricher.enrich(filas);
    }

    private Pageable pageable(Integer page, Integer size) {
        if (page == null || size == null) {
            return Pageable.unpaged();
        }
        return PageRequest.of(page, size);
    }
}
