package um.tesoreria.core.hexagonal.compras.compra.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientosEliminablesUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.LockProveedorMovimientosByIdsUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.GetBancoMovimientoByValorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.ExistsByProveedorMovimientoReferenciaUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByFechaUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaDetallesByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdFacturaUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.LockProveedorPagosByProveedorMovimientoIdPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByValorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientoByIdUseCase;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Lecturas y bloqueos de la eliminación de órdenes de pago anuladas sobre los puertos públicos de
 * los slices dueños. Los bloqueos van por repositorios Spring Data con {@code @Lock}, así que un
 * bloqueo vencido o un interbloqueo llegan traducidos como {@code ConcurrencyFailureException}.
 */
@Component
@RequiredArgsConstructor
public class OrdenPagoEliminacionGatewayAdapter implements OrdenPagoEliminacionGateway {

    private final LockProveedorMovimientosByIdsUseCase lockProveedorMovimientosUseCase;
    private final LockProveedorPagosByProveedorMovimientoIdPagoUseCase lockProveedorPagosUseCase;
    private final GetProveedorMovimientoByIdUseCase getProveedorMovimientoByIdUseCase;
    private final GetProveedorMovimientosEliminablesUseCase getProveedorMovimientosEliminablesUseCase;
    private final GetProveedorPagosByProveedorMovimientoIdPagoUseCase getProveedorPagosByPagoUseCase;
    private final GetProveedorPagosByProveedorMovimientoIdFacturaUseCase getProveedorPagosByFacturaUseCase;
    private final GetProveedorValoresByProveedorMovimientoIdUseCase getProveedorValoresByMovimientoUseCase;
    private final GetProveedorValoresByValorMovimientoIdUseCase getProveedorValoresByValorMovimientoUseCase;
    private final GetValorMovimientoByIdUseCase getValorMovimientoByIdUseCase;
    private final GetBancoMovimientoByValorMovimientoIdUseCase getBancoMovimientoByValorMovimientoIdUseCase;
    private final GetEntregaDetallesByProveedorMovimientoIdUseCase getEntregaDetallesUseCase;
    private final ExistsByProveedorMovimientoReferenciaUseCase existsByProveedorMovimientoReferenciaUseCase;
    private final GetEjercicioByIdUseCase getEjercicioByIdUseCase;
    private final GetEjercicioByFechaUseCase getEjercicioByFechaUseCase;
    private final SedeAccessValidator sedeAccessValidator;

    @Override
    public void bloquear(Long ordenPagoId) {
        lockProveedorMovimientosUseCase.lockProveedorMovimientosByIds(List.of(ordenPagoId));
        List<Long> facturas = lockProveedorPagosUseCase.lockProveedorPagos(ordenPagoId).stream()
                .map(pago -> pago.proveedorMovimientoIdFactura())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (!facturas.isEmpty()) {
            lockProveedorMovimientosUseCase.lockProveedorMovimientosByIds(facturas);
        }
    }

    @Override
    public Optional<MovimientoData> findMovimiento(Long proveedorMovimientoId) {
        return getProveedorMovimientoByIdUseCase.getProveedorMovimientoById(proveedorMovimientoId)
                .map(pm -> new MovimientoData(pm.getProveedorMovimientoId(), pm.getComprobanteId(), pm.getPrefijo(),
                        pm.getNumeroComprobante(), pm.getFechaComprobante(), pm.getFechaContable(),
                        pm.getFechaAnulacion(), pm.getNombreBeneficiario(), pm.getConcepto(), pm.getImporte(),
                        pm.getCancelado(), pm.getGeograficaId()));
    }

    @Override
    public List<MovimientoData> findEliminables(Integer ejercicioId) {
        return getProveedorMovimientosEliminablesUseCase.getProveedorMovimientosEliminables(ejercicioId).stream()
                .map(pm -> new MovimientoData(pm.getProveedorMovimientoId(), pm.getComprobanteId(), pm.getPrefijo(),
                        pm.getNumeroComprobante(), pm.getFechaComprobante(), pm.getFechaContable(),
                        pm.getFechaAnulacion(), pm.getNombreBeneficiario(), pm.getConcepto(), pm.getImporte(),
                        pm.getCancelado(), pm.getGeograficaId()))
                .toList();
    }

    @Override
    public List<AplicacionData> findAplicacionesByOrden(Long ordenPagoId) {
        return getProveedorPagosByPagoUseCase.getProveedorPagos(ordenPagoId).stream()
                .map(pago -> new AplicacionData(pago.proveedorPagoId(), pago.proveedorMovimientoIdPago(),
                        pago.proveedorMovimientoIdFactura(), pago.importeAplicado()))
                .toList();
    }

    @Override
    public List<AplicacionData> findAplicacionesByFactura(Long facturaId) {
        return getProveedorPagosByFacturaUseCase.getProveedorPagosByFactura(facturaId).stream()
                .map(pago -> new AplicacionData(pago.proveedorPagoId(), pago.proveedorMovimientoIdPago(),
                        pago.proveedorMovimientoIdFactura(), pago.importeAplicado()))
                .toList();
    }

    @Override
    public List<Long> findValorMovimientoIdsByOrden(Long ordenPagoId) {
        return getProveedorValoresByMovimientoUseCase.getProveedorValores(ordenPagoId).stream()
                .map(pv -> pv.valorMovimientoId())
                .toList();
    }

    @Override
    public List<Long> findOrdenIdsByValorMovimiento(Long valorMovimientoId) {
        return getProveedorValoresByValorMovimientoUseCase.getProveedorValoresByValorMovimientoId(valorMovimientoId)
                .stream()
                .map(pv -> pv.proveedorMovimientoId())
                .toList();
    }

    @Override
    public Optional<ValorData> findValorMovimiento(Long valorMovimientoId) {
        return getValorMovimientoByIdUseCase.getValorMovimientoById(valorMovimientoId)
                .map(v -> new ValorData(v.valorMovimientoId(), v.estado(), v.fechaEmision(),
                        v.fechaEfectivizacion(), v.fechaContable(), v.fechaContableAnulacion()));
    }

    @Override
    public Optional<BancoData> findBancoMovimientoByValorMovimiento(Long valorMovimientoId) {
        return getBancoMovimientoByValorMovimientoIdUseCase.getBancoMovimientoByValorMovimientoId(valorMovimientoId)
                .map(b -> new BancoData(b.bancoMovimientoId(), b.fecha(), b.fechaConciliacion(), b.fechaContable()));
    }

    @Override
    public boolean tieneCostosAsignados(Long proveedorMovimientoId) {
        return !getEntregaDetallesUseCase.getEntregaDetallesByProveedorMovimientoId(proveedorMovimientoId).isEmpty();
    }

    @Override
    public boolean referenciadaPorAsientos(Long proveedorMovimientoId) {
        return existsByProveedorMovimientoReferenciaUseCase.existsByProveedorMovimientoReferencia(proveedorMovimientoId);
    }

    @Override
    public Optional<EjercicioData> findEjercicio(Integer ejercicioId) {
        return getEjercicioByIdUseCase.getEjercicioById(ejercicioId)
                .map(e -> new EjercicioData(e.getEjercicioId(), bloqueado(e.getBloqueado())));
    }

    @Override
    public Optional<EjercicioData> findEjercicioByFecha(OffsetDateTime fecha) {
        return getEjercicioByFechaUseCase.getEjercicioByFecha(fecha.toLocalDate())
                .map(e -> new EjercicioData(e.getEjercicioId(), bloqueado(e.getBloqueado())));
    }

    @Override
    public Integer resolverGeografica(Long userId) {
        return sedeAccessValidator.resolverGeografica(userId, null);
    }

    @Override
    public void validarGeografica(Long userId, Integer geograficaId) {
        sedeAccessValidator.validarGeografica(userId, geograficaId);
    }

    private static boolean bloqueado(Byte bloqueado) {
        return bloqueado != null && bloqueado == 1;
    }
}
