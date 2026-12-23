package um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.web.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.GetBancariaByIdUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientoByIdUseCase;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ProveedorValorLegacyJsonMapper {

    private final GetCuentaByNumeroCuentaUseCase getCuentaUseCase;
    private final GetBancariaByIdUseCase getBancariaByIdUseCase;
    private final GetValorByIdUseCase getValorByIdUseCase;
    private final GetValorMovimientoByIdUseCase getValorMovimientoByIdUseCase;

    private Map<String, Object> cuenta(BigDecimal numeroCuenta) {
        if (numeroCuenta == null) {
            return null;
        }
        var cuenta = getCuentaUseCase.getCuentaByNumeroCuenta(numeroCuenta).orElse(null);
        if (cuenta == null) {
            return null;
        }
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("numeroCuenta", cuenta.getNumeroCuenta());
        json.put("nombre", cuenta.getNombre());
        json.put("integradora", cuenta.getIntegradora());
        json.put("grado", cuenta.getGrado());
        json.put("grado1", cuenta.getGrado1());
        json.put("grado2", cuenta.getGrado2());
        json.put("grado3", cuenta.getGrado3());
        json.put("grado4", cuenta.getGrado4());
        json.put("geograficaId", cuenta.getGeograficaId());
        json.put("fechaBloqueo", cuenta.getFechaBloqueo());
        json.put("visible", cuenta.getVisible());
        json.put("cuentaContableId", cuenta.getCuentaContableId());
        json.put("geografica", null);
        json.put("created", cuenta.getCreated());
        json.put("updated", cuenta.getUpdated());
        return json;
    }

    private Map<String, Object> valor(Integer valorId) {
        return getValorByIdUseCase.getValorById(valorId).map(valor -> {
            Map<String, Object> json = new LinkedHashMap<>();
            json.put("valorId", valor.valorId());
            json.put("concepto", valor.concepto());
            json.put("categoria", valor.categoria());
            json.put("retardo", valor.retardo());
            json.put("vencimiento", valor.vencimiento());
            json.put("proveedorId", valor.proveedorId());
            json.put("numeroCuenta", valor.numeroCuenta());
            json.put("cuenta", cuenta(valor.numeroCuenta()));
            json.put("created", valor.created());
            json.put("updated", valor.updated());
            return json;
        }).orElse(null);
    }

    private Map<String, Object> bancaria(Long bancariaId) {
        try {
            var b = getBancariaByIdUseCase.getBancariaById(bancariaId);
            Map<String, Object> json = new LinkedHashMap<>();
            json.put("bancariaId", b.getBancariaId());
            json.put("banco", b.getBanco());
            json.put("numero", b.getNumero());
            json.put("cbu", b.getCbu());
            json.put("titular", b.getTitular());
            json.put("cuit", b.getCuit());
            json.put("numeroCuenta", b.getNumeroCuenta());
            json.put("proveedorId", b.getProveedorId());
            json.put("cuenta", cuenta(b.getNumeroCuenta()));
            json.put("created", b.getCreated());
            json.put("updated", b.getUpdated());
            return json;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private Map<String, Object> valorMovimiento(Long valorMovimientoId) {
        return getValorMovimientoByIdUseCase.getValorMovimientoById(valorMovimientoId).map(vm -> {
            Map<String, Object> valor = vm.valorId() == null ? null : valor(vm.valorId());
            Map<String, Object> bancaria = vm.bancariaIdOrigen() == null ? null
                    : bancaria(vm.bancariaIdOrigen());
            Map<String, Object> json = new LinkedHashMap<>();
            json.put("valorMovimientoId", vm.valorMovimientoId());
            json.put("valorId", vm.valorId());
            json.put("fechaEmision", vm.fechaEmision());
            json.put("numero", vm.numero());
            json.put("bancariaIdOrigen", vm.bancariaIdOrigen());
            json.put("fechaEfectivizacion", vm.fechaEfectivizacion());
            json.put("importe", vm.importe());
            json.put("estado", vm.estado());
            json.put("nombreTitular", vm.nombreTitular());
            json.put("cuitTitular", vm.cuitTitular());
            json.put("reemplazo", vm.reemplazo());
            json.put("fechaContable", vm.fechaContable());
            json.put("ordenContable", vm.ordenContable());
            json.put("fechaContableAnulacion", vm.fechaContableAnulacion());
            json.put("ordenContableAnulacion", vm.ordenContableAnulacion());
            json.put("letras", vm.letras());
            json.put("valor", valor);
            json.put("bancaria", bancaria);
            json.put("created", vm.created());
            json.put("updated", vm.updated());
            return json;
        }).orElse(null);
    }

    public Map<String, Object> proveedorValor(ProveedorValor proveedorValor,
                                              Object proveedorMovimiento) {
        if (proveedorValor == null) {
            return null;
        }
        Map<String, Object> valorMovimiento = proveedorValor.valorMovimientoId() == null ? null
                : valorMovimiento(proveedorValor.valorMovimientoId());
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("proveedorValorId", proveedorValor.proveedorValorId());
        json.put("proveedorMovimientoId", proveedorValor.proveedorMovimientoId());
        json.put("orden", proveedorValor.orden());
        json.put("valorMovimientoId", proveedorValor.valorMovimientoId());
        json.put("valorMovimiento", valorMovimiento);
        json.put("proveedorMovimiento", proveedorMovimiento);
        json.put("created", proveedorValor.created());
        json.put("updated", proveedorValor.updated());
        return json;
    }
}
