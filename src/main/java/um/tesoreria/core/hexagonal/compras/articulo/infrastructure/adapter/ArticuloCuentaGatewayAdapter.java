package um.tesoreria.core.hexagonal.compras.articulo.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.model.ArticuloCuenta;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ArticuloCuentaGateway;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ArticuloCuentaGatewayAdapter implements ArticuloCuentaGateway {

    private final GetCuentaByNumeroCuentaUseCase getCuentaByNumeroCuentaUseCase;
    private final GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;

    @Override
    public Optional<ArticuloCuenta> findByNumeroCuenta(BigDecimal numeroCuenta) {
        if (numeroCuenta == null) {
            return Optional.empty();
        }
        var cuenta = getCuentaByNumeroCuentaUseCase.getCuentaByNumeroCuenta(numeroCuenta).orElse(null);
        return cuenta == null ? Optional.empty() : Optional.of(map(cuenta));
    }

    @Override
    public Map<BigDecimal, ArticuloCuenta> findByNumerosCuenta(List<BigDecimal> numerosCuenta) {
        Map<BigDecimal, ArticuloCuenta> result = new HashMap<>();
        if (numerosCuenta == null || numerosCuenta.isEmpty()) {
            return result;
        }
        for (var cuenta : getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(numerosCuenta)) {
            if (cuenta.getNumeroCuenta() != null) {
                result.put(cuenta.getNumeroCuenta(), map(cuenta));
            }
        }
        return result;
    }

    private ArticuloCuenta map(
            um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta cuenta) {
        return ArticuloCuenta.builder()
                .numeroCuenta(cuenta.getNumeroCuenta())
                .nombre(cuenta.getNombre())
                .integradora(cuenta.getIntegradora())
                .grado(cuenta.getGrado())
                .grado1(cuenta.getGrado1())
                .grado2(cuenta.getGrado2())
                .grado3(cuenta.getGrado3())
                .grado4(cuenta.getGrado4())
                .geograficaId(cuenta.getGeograficaId())
                .fechaBloqueo(cuenta.getFechaBloqueo())
                .visible(cuenta.getVisible())
                .cuentaContableId(cuenta.getCuentaContableId())
                .created(cuenta.getCreated())
                .updated(cuenta.getUpdated())
                .build();
    }
}
