package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.GetProductoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.AsientoHeaderUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoAsiento;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.CuentaIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.EjercicioIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.ItemAsientoIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.MovimientoIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.PagoIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.TipoChequeraResumen;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.TipoPagoResumen;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.AsientoIngresoGateway;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.DeleteAllByCuentaMovimientoIdInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByFechaUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.pago.domain.ports.in.PagoConsultaUseCase;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.ports.in.GetAllTipoPagoUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AsientoIngresoGatewayAdapter implements AsientoIngresoGateway {

    private final PagoConsultaUseCase pagoConsultaUseCase;
    private final GetEjercicioByFechaUseCase getEjercicioByFechaUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final GetProductoByIdUseCase getProductoByIdUseCase;
    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    private final GetAllTipoPagoUseCase getAllTipoPagoUseCase;
    private final FindAllByAsientoUseCase findAllByAsientoUseCase;
    private final AsientoHeaderUseCase asientoHeaderUseCase;
    private final CreateCuentaMovimientoUseCase createCuentaMovimientoUseCase;
    private final DeleteAllByCuentaMovimientoIdInUseCase deleteAllByCuentaMovimientoIdInUseCase;
    private final GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;
    private final ReservarOrdenContableUseCase reservarOrdenContableUseCase;

    @Override
    public List<TipoPagoResumen> findTiposPago() {
        return getAllTipoPagoUseCase.getAllTipoPago().stream()
                .map(tipo -> new TipoPagoResumen(tipo.getTipoPagoId(), tipo.getNombre()))
                .toList();
    }

    @Override
    public String facultadNombre(Integer facultadId) {
        if (facultadId == null) {
            return null;
        }
        return getFacultadByIdUseCase.getById(facultadId).map(facultad -> facultad.getNombre()).orElse(null);
    }

    @Override
    public String lectivoNombre(Integer lectivoId) {
        if (lectivoId == null) {
            return null;
        }
        return getLectivoByIdUseCase.getLectivoById(lectivoId).map(lectivo -> lectivo.getNombre()).orElse(null);
    }

    @Override
    public TipoChequeraResumen tipoChequera(Integer tipoChequeraId) {
        if (tipoChequeraId == null) {
            return null;
        }
        return getTipoChequeraByIdUseCase.getTipoChequeraById(tipoChequeraId)
                .map(tipo -> new TipoChequeraResumen(tipo.getNombre(), tipo.getGeograficaId()))
                .orElse(null);
    }

    @Override
    public String productoNombre(Integer productoId) {
        if (productoId == null) {
            return null;
        }
        return getProductoByIdUseCase.getProductoById(productoId).map(producto -> producto.getNombre()).orElse(null);
    }

    @Override
    public String geograficaNombre(Integer geograficaId) {
        if (geograficaId == null) {
            return null;
        }
        return getGeograficaByIdUseCase.getGeograficaById(geograficaId)
                .map(geografica -> geografica.getNombre()).orElse(null);
    }

    @Override
    public Optional<EjercicioIngreso> findEjercicioByFecha(LocalDate fecha) {
        return getEjercicioByFechaUseCase.getEjercicioByFecha(fecha)
                .map(ejercicio -> new EjercicioIngreso(ejercicio.getBloqueado()));
    }

    @Override
    public List<PagoIngreso> findPagos(Integer tipoPagoId, OffsetDateTime fecha) {
        return pagoConsultaUseCase.getPagos(tipoPagoId, fecha).stream()
                .map(pago -> PagoIngreso.builder()
                        .facultadId(pago.getFacultadId())
                        .tipoChequeraId(pago.getTipoChequeraId())
                        .chequeraSerieId(pago.getChequeraSerieId())
                        .productoId(pago.getProductoId())
                        .alternativaId(pago.getAlternativaId())
                        .cuotaId(pago.getCuotaId())
                        .orden(pago.getOrden())
                        .fecha(diaContable(pago.getFecha()))
                        .importe(pago.getImportePagado() == null ? BigDecimal.ZERO : pago.getImportePagado())
                        .tipoPagoId(pago.getTipoPagoId())
                        .chequeraPagoId(pago.getChequeraPagoId())
                        .chequeraPagoReemplazoId(pago.getChequeraPagoReemplazoId())
                        .build())
                .toList();
    }

    @Override
    public List<ItemAsientoIngreso> findItems(Integer tipoPagoId, OffsetDateTime fecha) {
        return pagoConsultaUseCase.getItems(tipoPagoId, fecha).stream()
                .map(item -> new ItemAsientoIngreso(item.getNumeroCuenta(), item.getDebita(), item.getImporte()))
                .toList();
    }

    @Override
    public List<MovimientoIngreso> findMovimientos(OffsetDateTime fecha, Integer orden, int itemDesde, int debita) {
        return findAllByAsientoUseCase.findAllByAsiento(fecha, orden, itemDesde, debita).stream()
                .map(movimiento -> MovimientoIngreso.builder()
                        .cuentaMovimientoId(movimiento.getCuentaMovimientoId())
                        .numeroCuenta(movimiento.getNumeroCuenta())
                        .cuentaNombre(movimiento.getCuenta() == null ? null : movimiento.getCuenta().getNombre())
                        .debita(movimiento.getDebita())
                        .comprobanteId(movimiento.getComprobanteId())
                        .concepto(movimiento.getConcepto())
                        .importe(movimiento.getImporte())
                        .build())
                .toList();
    }

    @Override
    public Optional<AsientoIngresoAsiento> findAsiento(OffsetDateTime fecha, Integer orden) {
        return asientoHeaderUseCase.find(fecha, orden)
                .map(asiento -> new AsientoIngresoAsiento(asiento.asientoId(), asiento.vinculo()));
    }

    @Override
    public void crearAsiento(OffsetDateTime fecha, Integer orden, String vinculo) {
        asientoHeaderUseCase.create(fecha, orden, vinculo, null);
    }

    @Override
    public void eliminarAsiento(Long asientoId) {
        asientoHeaderUseCase.deleteById(asientoId);
    }

    @Override
    public List<CuentaIngreso> findCuentas(List<BigDecimal> numerosCuenta) {
        return getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(numerosCuenta).stream()
                .map(cuenta -> new CuentaIngreso(cuenta.getNumeroCuenta(), cuenta.getNombre()))
                .toList();
    }

    @Override
    public void crearMovimiento(OffsetDateTime fecha, Integer orden, Integer item, MovimientoIngreso movimiento) {
        createCuentaMovimientoUseCase.createCuentaMovimientoCompleto(fecha, orden, item,
                movimiento.getNumeroCuenta(), movimiento.getDebita(), movimiento.getComprobanteId(),
                movimiento.getConcepto(), movimiento.getImporte(), null, null, null, null, null, null, null);
    }

    @Override
    public void eliminarMovimientos(List<Long> cuentaMovimientoIds) {
        deleteAllByCuentaMovimientoIdInUseCase.deleteAllByCuentaMovimientoIdIn(cuentaMovimientoIds);
    }

    @Override
    public Integer reservarOrden(OffsetDateTime fecha) {
        return reservarOrdenContableUseCase.reservar(fecha);
    }

    private static OffsetDateTime diaContable(OffsetDateTime fecha) {
        if (fecha == null) {
            return null;
        }
        return fecha.toLocalDate().atStartOfDay().atOffset(fecha.getOffset());
    }
}
