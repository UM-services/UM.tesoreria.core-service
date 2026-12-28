package um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.web.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.GetBancariaByIdUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.Valor;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ValorMovimientoLegacyJsonMapper {

    private final GetCuentaByNumeroCuentaUseCase getCuentaUseCase;
    private final GetBancariaByIdUseCase getBancariaByIdUseCase;

    public Map<String, Object> cuenta(BigDecimal numeroCuenta) {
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

    public Map<String, Object> valor(Valor valor) {
        if (valor == null) {
            return null;
        }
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
    }

    public Map<String, Object> bancaria(Long bancariaId) {
        if (bancariaId == null) {
            return null;
        }
        try {
            var bancaria = getBancariaByIdUseCase.getBancariaById(bancariaId);
            Map<String, Object> json = new LinkedHashMap<>();
            json.put("bancariaId", bancaria.getBancariaId());
            json.put("banco", bancaria.getBanco());
            json.put("numero", bancaria.getNumero());
            json.put("cbu", bancaria.getCbu());
            json.put("titular", bancaria.getTitular());
            json.put("cuit", bancaria.getCuit());
            json.put("numeroCuenta", bancaria.getNumeroCuenta());
            json.put("proveedorId", bancaria.getProveedorId());
            json.put("cuenta", cuenta(bancaria.getNumeroCuenta()));
            json.put("created", bancaria.getCreated());
            json.put("updated", bancaria.getUpdated());
            return json;
        } catch (RuntimeException e) {
            return null;
        }
    }

    public Map<String, Object> valorMovimiento(ValorMovimiento vm, Map<String, Object> valor,
                                               Map<String, Object> bancaria) {
        if (vm == null) {
            return null;
        }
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
    }
}
