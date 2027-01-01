package um.tesoreria.core.hexagonal.contable.cuenta.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.CuentaMensual;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.CuentaMensualUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.out.CuentaMensualRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CuentaMensualService implements CuentaMensualUseCase {

    private static final BigDecimal INGRESOS_DESDE = new BigDecimal("30000000000");
    private static final BigDecimal INGRESOS_HASTA = new BigDecimal("39999999999");
    private static final BigDecimal GASTOS_DESDE = new BigDecimal("40000000000");
    private static final BigDecimal GASTOS_HASTA = new BigDecimal("49999999999");
    private static final BigDecimal BIENES_USO_DESDE = new BigDecimal("10400000000");
    private static final BigDecimal BIENES_USO_HASTA = new BigDecimal("10499999999");

    private final CuentaMensualRepository repository;

    @Override
    public List<CuentaMensual> findIngresosByMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMesAndCuentaBetween(anho, mes, INGRESOS_DESDE, INGRESOS_HASTA);
    }

    @Override
    public List<CuentaMensual> findGastosByMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMesAndCuentaBetween(anho, mes, GASTOS_DESDE, GASTOS_HASTA);
    }

    @Override
    public List<CuentaMensual> findBienesUsoByMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMesAndCuentaBetween(anho, mes, BIENES_USO_DESDE, BIENES_USO_HASTA);
    }
}
