package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.CuentaMensual;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.out.CuentaMensualRepository;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.mapper.CuentaMensualMapper;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.repository.JpaCuentaMensualRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaCuentaMensualRepositoryAdapter implements CuentaMensualRepository {

    private final JpaCuentaMensualRepository jpaRepository;
    private final CuentaMensualMapper mapper;

    @Override
    public List<CuentaMensual> findAllByAnhoAndMesAndCuentaBetween(Integer anho, Integer mes, BigDecimal desde,
                                                                  BigDecimal hasta) {
        return jpaRepository.findAllByAnhoAndMesAndCuentaBetween(anho, mes, desde, hasta).stream()
                .map(mapper::toDomain).toList();
    }
}
