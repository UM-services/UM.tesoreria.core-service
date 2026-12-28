package um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.CuentaMensual;

import java.math.BigDecimal;
import java.util.List;

public interface CuentaMensualRepository {
    List<CuentaMensual> findAllByAnhoAndMesAndCuentaBetween(Integer anho, Integer mes, BigDecimal desde, BigDecimal hasta);
}
