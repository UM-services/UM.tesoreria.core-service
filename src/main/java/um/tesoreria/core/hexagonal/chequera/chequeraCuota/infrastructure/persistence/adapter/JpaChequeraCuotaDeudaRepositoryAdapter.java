package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaDeudaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.mapper.ChequeraCuotaDeudaMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository.JpaChequeraCuotaDeudaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaChequeraCuotaDeudaRepositoryAdapter implements ChequeraCuotaDeudaRepository {

    private final JpaChequeraCuotaDeudaRepository jpaRepository;
    private final ChequeraCuotaDeudaMapper mapper;

    @Override
    public List<ChequeraCuotaDeuda> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta,
                                                                 Integer page, Integer size) {
        return jpaRepository.findAllByVencimiento1Between(desde, hasta, pageable(page, size)).stream()
                .map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByVencimiento1BetweenAndFacultadIdIn(OffsetDateTime desde,
                                                                                 OffsetDateTime hasta,
                                                                                 List<Integer> facultadIds,
                                                                                 Integer page, Integer size) {
        return jpaRepository.findAllByVencimiento1BetweenAndFacultadIdIn(desde, hasta, facultadIds, pageable(page, size)).stream()
                .map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByVencimiento1BetweenAndChequeraIdIn(OffsetDateTime desde,
                                                                                 OffsetDateTime hasta,
                                                                                 Integer page, Integer size,
                                                                                 List<Long> chequeraIds) {
        return jpaRepository.findAllByVencimiento1BetweenAndChequeraIdIn(desde, hasta, pageable(page, size), chequeraIds).stream()
                .map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByTipoChequeraIdInAndVencimiento1Between(List<Integer> tipoChequeraIds,
                                                                                     OffsetDateTime desde,
                                                                                     OffsetDateTime hasta) {
        return jpaRepository.findAllByTipoChequeraIdInAndVencimiento1Between(tipoChequeraIds, desde, hasta).stream()
                .map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Integer mes, Integer anho, Byte baja, Byte pagado,
            OffsetDateTime vencimiento, BigDecimal importe) {
        return jpaRepository
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, lectivoId, mes, anho, baja, pagado, vencimiento, importe)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer lectivoId, Byte baja, Byte pagado, OffsetDateTime vencimiento,
            BigDecimal importe) {
        return jpaRepository
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, lectivoId, baja, pagado, vencimiento, importe)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
            Integer geograficaId, Integer mes, Integer anho, Byte baja, Byte pagado, BigDecimal importe) {
        return jpaRepository
                .findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                        geograficaId, mes, anho, baja, pagado, importe)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    private Pageable pageable(Integer page, Integer size) {
        return page == null || size == null ? null : PageRequest.of(page, size);
    }

}
