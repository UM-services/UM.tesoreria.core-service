package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedorByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimientoAsiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out.CuentaMovimientoAsientoRepository;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.entity.CuentaMovimientoAsientoEntity;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.mapper.CuentaMovimientoAsientoMapper;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.repository.JpaCuentaMovimientoAsientoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaCuentaMovimientoAsientoRepositoryAdapter implements CuentaMovimientoAsientoRepository {

    private final JpaCuentaMovimientoAsientoRepository jpaRepository;
    private final CuentaMovimientoAsientoMapper mapper;
    private final GetCuentaByNumeroCuentaUseCase getCuentaByNumeroCuentaUseCase;
    private final GetProveedorByIdUseCase getProveedorByIdUseCase;
    private final GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    private final GetProveedorMovimientoByIdUseCase getProveedorMovimientoByIdUseCase;

    @Override
    public List<CuentaMovimientoAsiento> findAllByAsientoIn(List<String> asientos) {
        return jpaRepository.findAllByAsientoIn(asientos).stream().map(this::toDomain).toList();
    }

    private CuentaMovimientoAsiento toDomain(CuentaMovimientoAsientoEntity entity) {
        CuentaMovimientoAsiento domain = mapper.toDomain(entity);
        if (domain == null) return null;
        if (entity.getNumeroCuenta() != null) {
            domain.setCuenta(getCuentaByNumeroCuentaUseCase.getCuentaByNumeroCuenta(entity.getNumeroCuenta())
                    .map(cuenta -> (Object) cuenta).orElse(null));
        }
        if (entity.getProveedorId() != null) {
            domain.setProveedor(getProveedorByIdUseCase.getProveedorById(entity.getProveedorId())
                    .map(proveedor -> (Object) proveedor).orElse(null));
        }
        if (entity.getComprobanteId() != null) {
            domain.setComprobante(getComprobanteByIdUseCase.getComprobanteById(entity.getComprobanteId())
                    .map(comprobante -> (Object) comprobante).orElse(null));
        }
        if (entity.getProveedorMovimientoId() != null) {
            domain.setProveedorMovimiento(getProveedorMovimientoByIdUseCase
                    .getProveedorMovimientoById(entity.getProveedorMovimientoId())
                    .map(movimiento -> (Object) movimiento).orElse(null));
        }
        if (entity.getProveedorMovimientoIdOrdenPago() != null) {
            domain.setOrdenPago(getProveedorMovimientoByIdUseCase
                    .getProveedorMovimientoById(entity.getProveedorMovimientoIdOrdenPago())
                    .map(movimiento -> (Object) movimiento).orElse(null));
        }
        return domain;
    }
}
