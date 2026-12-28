package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoAsiento;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoAsientoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.mapper.ChequeraPagoAsientoMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository.JpaChequeraPagoAsientoRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaChequeraPagoAsientoRepositoryAdapter implements ChequeraPagoAsientoRepository {

    private final JpaChequeraPagoAsientoRepository jpaRepository;
    private final ChequeraPagoAsientoMapper mapper;

    @Override
    public List<ChequeraPagoAsiento> findAllByTipoPagoIdAndFecha(Integer tipoPagoId, OffsetDateTime fecha) {
        return jpaRepository.findAllByTipoPagoIdAndFecha(tipoPagoId, fecha).stream()
                .map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
                                                                        Long chequeraSerieId) {
        jpaRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public void deleteAllByTipoPagoIdAndFechaGreaterThanEqualAndFechaLessThan(Integer tipoPagoId,
                                                                             OffsetDateTime desde,
                                                                             OffsetDateTime hasta) {
        jpaRepository.deleteAllByTipoPagoIdAndFechaGreaterThanEqualAndFechaLessThan(tipoPagoId, desde, hasta);
    }

    @Override
    public List<ChequeraPagoAsiento> saveAll(List<ChequeraPagoAsiento> asientos) {
        return jpaRepository.saveAll(asientos.stream().map(mapper::toEntity).collect(Collectors.toList())).stream()
                .map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public void flush() {
        jpaRepository.flush();
    }

}
