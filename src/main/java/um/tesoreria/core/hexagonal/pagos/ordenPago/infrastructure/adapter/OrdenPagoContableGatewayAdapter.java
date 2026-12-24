package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.CreateBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.GetLastBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.DeleteByCuentaMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.UpdateEntregaAsientoUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoBancoMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoCuentaMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoContableGateway;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.CreateProveedorPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.CreateProveedorValorUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.CreateValorMovimientoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.ExistsValorMovimientoByBancoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.UpdateValorMovimientoAsientoUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OrdenPagoContableGatewayAdapter implements OrdenPagoContableGateway {

    private final ReservarOrdenContableUseCase reservarOrdenContableUseCase;
    private final AsientoHeaderUseCase asientoHeaderUseCase;
    private final FindAllByAsientoUseCase findAllByAsientoUseCase;
    private final CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    private final DeleteByCuentaMovimientoIdUseCase deleteByCuentaMovimientoIdUseCase;
    private final CreateValorMovimientoUseCase createValorMovimientoUseCase;
    private final ExistsValorMovimientoByBancoUseCase existsValorMovimientoByBancoUseCase;
    private final UpdateValorMovimientoAsientoUseCase updateValorMovimientoAsientoUseCase;
    private final CreateProveedorPagoUseCase createProveedorPagoUseCase;
    private final CreateProveedorValorUseCase createProveedorValorUseCase;
    private final GetLastBancoMovimientoUseCase getLastBancoMovimientoUseCase;
    private final CreateBancoMovimientoUseCase createBancoMovimientoUseCase;
    private final UpdateEntregaAsientoUseCase updateEntregaAsientoUseCase;

    @Override
    public Integer reservarOrdenContable(OffsetDateTime fecha) {
        return reservarOrdenContableUseCase.reservar(fecha);
    }

    @Override
    public boolean existeAsiento(OffsetDateTime fecha, Integer orden) {
        return asientoHeaderUseCase.find(fecha, orden).isPresent();
    }

    @Override
    public void crearAsiento(OffsetDateTime fecha, Integer orden, String vinculo) {
        asientoHeaderUseCase.create(fecha, orden, vinculo, null);
    }

    @Override
    public List<OrdenPagoCuentaMovimiento> findLineasAsiento(OffsetDateTime fecha, Integer orden) {
        return findAllByAsientoUseCase.findAllByAsiento(fecha, orden, 0, 2).stream()
                .map(cm -> OrdenPagoCuentaMovimiento.builder()
                        .cuentaMovimientoId(cm.getCuentaMovimientoId())
                        .fechaContable(cm.getFechaContable())
                        .ordenContable(cm.getOrdenContable())
                        .item(cm.getItem())
                        .numeroCuenta(cm.getNumeroCuenta())
                        .debita(cm.getDebita())
                        .comprobanteId(cm.getComprobanteId())
                        .concepto(cm.getConcepto())
                        .importe(cm.getImporte())
                        .proveedorId(cm.getProveedorId())
                        .numeroAnulado(cm.getNumeroAnulado())
                        .version(cm.getVersion())
                        .proveedorMovimientoId(cm.getProveedorMovimientoId())
                        .proveedorMovimientoIdOrdenPago(cm.getProveedorMovimientoIdOrdenPago())
                        .apertura(cm.getApertura())
                        .trackId(cm.getTrackId())
                        .build())
                .toList();
    }

    @Override
    public void crearCuentaMovimiento(OrdenPagoCuentaMovimiento linea) {
        createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(linea.getFechaContable(),
                linea.getOrdenContable(), linea.getItem(), linea.getNumeroCuenta(), linea.getDebita(),
                linea.getComprobanteId(), linea.getConcepto(), linea.getImporte(), linea.getProveedorId(),
                linea.getNumeroAnulado(), linea.getVersion(), linea.getProveedorMovimientoId(),
                linea.getProveedorMovimientoIdOrdenPago(), linea.getApertura(), linea.getTrackId());
    }

    @Override
    public void eliminarCuentaMovimiento(Long cuentaMovimientoId) {
        deleteByCuentaMovimientoIdUseCase.deleteByCuentaMovimientoId(cuentaMovimientoId);
    }

    @Override
    public boolean existeValorMovimientoPorBanco(Integer valorId, Long numero, Long bancariaIdOrigen) {
        return existsValorMovimientoByBancoUseCase.existsByBanco(valorId, numero, bancariaIdOrigen);
    }

    @Override
    public OrdenPagoValorMovimiento crearValorMovimiento(OrdenPagoValorMovimiento valor) {
        var creado = createValorMovimientoUseCase.createValorMovimiento(
                new CreateValorMovimientoUseCase.ValorMovimientoRequest(
                        valor.getValorId(), valor.getFechaEmision(), valor.getNumero(), valor.getBancariaIdOrigen(),
                        valor.getFechaEfectivizacion(), valor.getImporte(), valor.getEstado(),
                        valor.getNombreTitular(), valor.getCuitTitular(), valor.getReemplazo(),
                        valor.getFechaContable(), valor.getOrdenContable(), valor.getLetras(),
                        valor.getFechaContableAnulacion(), valor.getOrdenContableAnulacion()));
        return new OrdenPagoValorMovimiento(creado.valorMovimientoId(), creado.valorId(), creado.fechaEmision(),
                creado.numero(), creado.bancariaIdOrigen(), creado.fechaEfectivizacion(), creado.importe(),
                creado.estado(), creado.nombreTitular(), creado.cuitTitular(), creado.reemplazo(),
                creado.fechaContable(), creado.ordenContable(), creado.letras(), creado.fechaContableAnulacion(),
                creado.ordenContableAnulacion());
    }

    @Override
    public void actualizarAsientoValor(Long valorMovimientoId, OffsetDateTime fechaContable, Integer ordenContable) {
        updateValorMovimientoAsientoUseCase.updateAsiento(valorMovimientoId, fechaContable, ordenContable);
    }

    @Override
    public void crearProveedorPago(Long proveedorMovimientoIdPago, Long proveedorMovimientoIdFactura,
                                   BigDecimal importeAplicado, OffsetDateTime fechaPago, Byte trazaContable) {
        createProveedorPagoUseCase.createProveedorPago(proveedorMovimientoIdPago, proveedorMovimientoIdFactura,
                importeAplicado, fechaPago, trazaContable);
    }

    @Override
    public void crearProveedorValor(Long proveedorMovimientoId, Integer orden, Long valorMovimientoId) {
        createProveedorValorUseCase.createProveedorValor(proveedorMovimientoId, orden, valorMovimientoId);
    }

    @Override
    public Long siguienteOrdenBanco(Long bancariaId, OffsetDateTime fecha) {
        return getLastBancoMovimientoUseCase.getLastBancoMovimiento(bancariaId, fecha)
                .map(banco -> banco.orden() + 1)
                .orElse(1L);
    }

    @Override
    public void crearBancoMovimiento(OrdenPagoBancoMovimiento movimiento) {
        createBancoMovimientoUseCase.createBancoMovimiento(new CreateBancoMovimientoUseCase.BancoMovimientoRequest(
                movimiento.bancariaId(), movimiento.fecha(), movimiento.orden(), movimiento.tipo(),
                movimiento.numeroComprobante(), movimiento.concepto(), movimiento.importe(),
                movimiento.numeroCuenta(), movimiento.debita(), movimiento.fechaConciliacion(), movimiento.anulado(),
                movimiento.fechaContable(), movimiento.ordenContable(), movimiento.valorMovimientoId()));
    }

    @Override
    public void actualizarAsientoEntrega(Long entregaId, OffsetDateTime fechaContable, Integer ordenContable) {
        updateEntregaAsientoUseCase.updateAsiento(entregaId, fechaContable, ordenContable);
    }

}
