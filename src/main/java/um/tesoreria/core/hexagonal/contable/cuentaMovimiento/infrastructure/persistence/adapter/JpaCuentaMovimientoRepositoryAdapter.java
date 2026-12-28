package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedorByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.ClaveMovimientoContable;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.ComprobanteVinculado;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaVinculada;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.LineaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.ProveedorMovimientoVinculado;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.ProveedorVinculado;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.SumaCuenta;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.TrackVinculado;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out.CuentaMovimientoRepository;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.entity.CuentaMovimientoEntity;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.mapper.CuentaMovimientoMapper;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.repository.JpaCuentaMovimientoRepository;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.repository.LineaMovimientoProjection;
import um.tesoreria.core.hexagonal.track.domain.ports.in.GetTrackByIdUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaCuentaMovimientoRepositoryAdapter implements CuentaMovimientoRepository {

    /** Orden estable de las líneas: hay grupos con la misma fecha, orden e ítem, y el id desempata. */
    private static final Sort ORDEN_LINEAS = Sort.by("fechaContable", "ordenContable", "item", "cuentaMovimientoId")
            .ascending();

    private final JpaCuentaMovimientoRepository jpaCuentaMovimientoRepository;
    private final CuentaMovimientoMapper cuentaMovimientoMapper;
    private final GetCuentaByNumeroCuentaUseCase getCuentaByNumeroCuentaUseCase;
    private final GetProveedorByIdUseCase getProveedorByIdUseCase;
    private final GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    private final ObjectProvider<GetProveedorMovimientoByIdUseCase> getProveedorMovimientoByIdUseCaseProvider;
    private final GetTrackByIdUseCase getTrackByIdUseCase;

    @Override
    public boolean existsByFechaContableBetween(OffsetDateTime desde, OffsetDateTime hasta) {
        return jpaCuentaMovimientoRepository.existsByFechaContableBetween(desde, hasta);
    }

    @Override
    public boolean existsByProveedorMovimientoReferencia(Long proveedorMovimientoId) {
        return jpaCuentaMovimientoRepository.existsByProveedorMovimientoIdOrProveedorMovimientoIdOrdenPago(
                proveedorMovimientoId, proveedorMovimientoId);
    }

    @Override
    public Set<ClaveMovimientoContable> findClavesDesde(OffsetDateTime fechaContableDesde) {
        return jpaCuentaMovimientoRepository.findClavesDesde(fechaContableDesde);
    }

    @Override
    public List<CuentaMovimiento> findAllByNumeroCuenta(BigDecimal numeroCuenta) {
        Referencias referencias = new Referencias();
        return jpaCuentaMovimientoRepository.findAllByNumeroCuenta(numeroCuenta).stream()
                .map(entity -> toDomain(entity, referencias))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<CuentaMovimiento> findTopByNumeroCuenta(BigDecimal numeroCuenta) {
        Referencias referencias = new Referencias();
        return jpaCuentaMovimientoRepository.findTopByNumeroCuenta(numeroCuenta)
                .map(entity -> toDomain(entity, referencias));
    }

    @Override
    public List<CuentaMovimiento> findAllByFechaContableAndOrdenContableAndItemGreaterThanEqual(
            OffsetDateTime fechaContable, Integer ordenContable, Integer item) {
        Referencias referencias = new Referencias();
        return jpaCuentaMovimientoRepository
                .findAllByFechaContableAndOrdenContableAndItemGreaterThanEqual(
                        fechaContable, ordenContable, item,
                        Sort.by("debita").descending().and(Sort.by("item").ascending())).stream()
                .map(entity -> toDomain(entity, referencias))
                .collect(Collectors.toList());
    }

    @Override
    public List<CuentaMovimiento> findAllByFechaContableAndOrdenContableAndDebitaAndItemGreaterThanEqual(
            OffsetDateTime fechaContable, Integer ordenContable, Byte debita, Integer item) {
        Referencias referencias = new Referencias();
        return jpaCuentaMovimientoRepository
                .findAllByFechaContableAndOrdenContableAndDebitaAndItemGreaterThanEqual(
                        fechaContable, ordenContable, debita, item,
                        Sort.by("debita").descending().and(Sort.by("item").ascending())).stream()
                .map(entity -> toDomain(entity, referencias))
                .collect(Collectors.toList());
    }

    @Override
    public List<CuentaMovimiento> findAllByProveedorMovimientoId(Long proveedorMovimientoId) {
        Referencias referencias = new Referencias();
        return jpaCuentaMovimientoRepository
                .findAllByProveedorMovimientoId(proveedorMovimientoId,
                        Sort.by("debita").descending().and(Sort.by("fechaContable").ascending())
                                .and(Sort.by("ordenContable").ascending()).and(Sort.by("item").ascending())).stream()
                .map(entity -> toDomain(entity, referencias))
                .collect(Collectors.toList());
    }

    @Override
    public List<CuentaMovimiento> findAllByNumeroCuentaAndFechaContableBetweenAndApertura(
            BigDecimal numeroCuenta, OffsetDateTime desde, OffsetDateTime hasta, Byte apertura) {
        Referencias referencias = new Referencias();
        return jpaCuentaMovimientoRepository
                .findAllByNumeroCuentaAndFechaContableBetweenAndApertura(
                        numeroCuenta, desde, hasta, apertura,
                        Sort.by("fechaContable").ascending().and(Sort.by("ordenContable").ascending())).stream()
                .map(entity -> toDomain(entity, referencias))
                .collect(Collectors.toList());
    }

    @Override
    public List<LineaMovimiento> findLineasByFechaContable(OffsetDateTime desde, OffsetDateTime hasta, int limite) {
        return jpaCuentaMovimientoRepository
                .findAllByFechaContableGreaterThanEqualAndFechaContableLessThan(desde, hasta, ORDEN_LINEAS, Limit.of(limite))
                .stream().map(JpaCuentaMovimientoRepositoryAdapter::toLinea).collect(Collectors.toList());
    }

    @Override
    public List<LineaMovimiento> findLineasByAsiento(OffsetDateTime desde, OffsetDateTime hasta, Integer ordenContable) {
        return jpaCuentaMovimientoRepository
                .findAllByFechaContableGreaterThanEqualAndFechaContableLessThanAndOrdenContable(desde, hasta,
                        ordenContable, ORDEN_LINEAS)
                .stream().map(JpaCuentaMovimientoRepositoryAdapter::toLinea).collect(Collectors.toList());
    }

    private static LineaMovimiento toLinea(LineaMovimientoProjection l) {
        return new LineaMovimiento(l.getCuentaMovimientoId(), l.getFechaContable(), l.getOrdenContable(),
                l.getItem(), l.getNumeroCuenta(), l.getDebita(), l.getImporte(), l.getConcepto(),
                l.getComprobanteId(), l.getProveedorId(), l.getApertura());
    }

    @Override
    public long countByFechaContable(OffsetDateTime desde, OffsetDateTime hasta) {
        return jpaCuentaMovimientoRepository.countByFechaContableGreaterThanEqualAndFechaContableLessThan(desde, hasta);
    }

    @Override
    public List<SumaCuenta> sumarPorCuenta(OffsetDateTime desde, OffsetDateTime hasta, Byte apertura) {
        // debita = 1 es debe y debita = 0 es haber, igual que ContabilidadService.saldoPeriodo; otro valor no suma.
        Map<BigDecimal, BigDecimal[]> acumulado = new LinkedHashMap<>();
        for (var movimiento : jpaCuentaMovimientoRepository.findAllByFechaContableBetweenAndApertura(desde, hasta, apertura)) {
            BigDecimal importe = movimiento.getImporte() == null ? BigDecimal.ZERO : movimiento.getImporte();
            BigDecimal[] par = acumulado.computeIfAbsent(movimiento.getNumeroCuenta(),
                    cuenta -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if (movimiento.getDebita() == 1) {
                par[0] = par[0].add(importe);
            } else if (movimiento.getDebita() == 0) {
                par[1] = par[1].add(importe);
            }
        }
        return acumulado.entrySet().stream()
                .map(e -> new SumaCuenta(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<CuentaMovimiento> findTopByFechaContableOrderByOrdenContableDesc(OffsetDateTime fechaContable) {
        Referencias referencias = new Referencias();
        return jpaCuentaMovimientoRepository.findTopByFechaContableOrderByOrdenContableDesc(fechaContable)
                .map(entity -> toDomain(entity, referencias));
    }

    @Override
    public Optional<CuentaMovimiento> findByCuentaMovimientoId(Long cuentaMovimientoId) {
        Referencias referencias = new Referencias();
        return jpaCuentaMovimientoRepository.findByCuentaMovimientoId(cuentaMovimientoId)
                .map(entity -> toDomain(entity, referencias));
    }

    @Override
    public CuentaMovimiento save(CuentaMovimiento cuentaMovimiento) {
        var entity = cuentaMovimientoMapper.toEntity(cuentaMovimiento);
        var saved = jpaCuentaMovimientoRepository.save(entity);
        return cuentaMovimientoMapper.toDomainModel(saved);
    }

    @Override
    public void deleteAllByFechaContableAndOrdenContable(OffsetDateTime fechaContable, Integer ordenContable) {
        jpaCuentaMovimientoRepository.deleteAllByFechaContableAndOrdenContable(fechaContable, ordenContable);
    }

    @Override
    public void deleteByCuentaMovimientoId(Long cuentaMovimientoId) {
        jpaCuentaMovimientoRepository.deleteByCuentaMovimientoId(cuentaMovimientoId);
    }

    @Override
    public void deleteAllByCuentaMovimientoIdIn(List<Long> cuentaMovimientoIds) {
        jpaCuentaMovimientoRepository.deleteAllByCuentaMovimientoIdIn(cuentaMovimientoIds);
    }

    private CuentaMovimiento toDomain(CuentaMovimientoEntity entity, Referencias referencias) {
        CuentaMovimiento domain = cuentaMovimientoMapper.toDomainModel(entity);
        if (domain == null) {
            return null;
        }
        domain.setCuenta(referencias.cuenta(domain.getNumeroCuenta()));
        domain.setProveedor(referencias.proveedor(domain.getProveedorId()));
        domain.setComprobante(referencias.comprobante(domain.getComprobanteId()));
        domain.setProveedorMovimiento(referencias.proveedorMovimiento(domain.getProveedorMovimientoId()));
        domain.setOrdenPago(referencias.proveedorMovimiento(domain.getProveedorMovimientoIdOrdenPago()));
        domain.setTrack(referencias.track(domain.getTrackId()));
        return domain;
    }

    private final class Referencias {
        private final Map<BigDecimal, Optional<CuentaVinculada>> cuentas = new HashMap<>();
        private final Map<Integer, Optional<ProveedorVinculado>> proveedores = new HashMap<>();
        private final Map<Integer, Optional<ComprobanteVinculado>> comprobantes = new HashMap<>();
        private final Map<Long, Optional<ProveedorMovimientoVinculado>> movimientos = new HashMap<>();
        private final Map<Long, Optional<TrackVinculado>> tracks = new HashMap<>();

        CuentaVinculada cuenta(BigDecimal numeroCuenta) {
            if (numeroCuenta == null) {
                return null;
            }
            BigDecimal clave = numeroCuenta.stripTrailingZeros();
            return cuentas.computeIfAbsent(clave, key -> getCuentaByNumeroCuentaUseCase
                    .getCuentaByNumeroCuenta(numeroCuenta)
                    .map(cuenta -> toCuenta(cuenta.getNumeroCuenta(), cuenta.getNombre(),
                            cuenta.getIntegradora(), cuenta.getGrado(), cuenta.getGrado1(), cuenta.getGrado2(),
                            cuenta.getGrado3(), cuenta.getGrado4(), cuenta.getGeograficaId(),
                            cuenta.getFechaBloqueo(), cuenta.getVisible(), cuenta.getCuentaContableId())))
                    .orElse(null);
        }

        ProveedorVinculado proveedor(Integer proveedorId) {
            if (proveedorId == null) {
                return null;
            }
            return proveedores.computeIfAbsent(proveedorId, key -> getProveedorByIdUseCase
                    .getProveedorById(key)
                    .map(proveedor -> {
                        var cuenta = proveedor.getCuenta();
                        return ProveedorVinculado.builder()
                                .proveedorId(proveedor.getProveedorId())
                                .cuit(proveedor.getCuit())
                                .nombreFantasia(proveedor.getNombreFantasia())
                                .razonSocial(proveedor.getRazonSocial())
                                .ordenCheque(proveedor.getOrdenCheque())
                                .domicilio(proveedor.getDomicilio())
                                .telefono(proveedor.getTelefono())
                                .fax(proveedor.getFax())
                                .celular(proveedor.getCelular())
                                .email(proveedor.getEmail())
                                .emailInterno(proveedor.getEmailInterno())
                                .numeroCuenta(proveedor.getNumeroCuenta())
                                .habilitado(proveedor.getHabilitado())
                                .cbu(proveedor.getCbu())
                                .cuenta(cuenta == null ? null : toCuenta(cuenta.getNumeroCuenta(),
                                        cuenta.getNombre(), cuenta.getIntegradora(), cuenta.getGrado(),
                                        cuenta.getGrado1(), cuenta.getGrado2(), cuenta.getGrado3(),
                                        cuenta.getGrado4(), cuenta.getGeograficaId(), cuenta.getFechaBloqueo(),
                                        cuenta.getVisible(), cuenta.getCuentaContableId()))
                                .build();
                    })).orElse(null);
        }

        ComprobanteVinculado comprobante(Integer comprobanteId) {
            if (comprobanteId == null) {
                return null;
            }
            return comprobantes.computeIfAbsent(comprobanteId, key -> getComprobanteByIdUseCase
                    .getComprobanteById(key)
                    .map(comprobante -> ComprobanteVinculado.builder()
                            .comprobanteId(comprobante.getComprobanteId())
                            .descripcion(comprobante.getDescripcion())
                            .tipoTransaccionId(comprobante.getTipoTransaccionId())
                            .ordenPago(comprobante.getOrdenPago())
                            .aplicaPendiente(comprobante.getAplicaPendiente())
                            .cuentaCorriente(comprobante.getCuentaCorriente())
                            .debita(comprobante.getDebita())
                            .diasVigencia(comprobante.getDiasVigencia())
                            .facturacionElectronica(comprobante.getFacturacionElectronica())
                            .comprobanteAfipId(comprobante.getComprobanteAfipId())
                            .puntoVenta(comprobante.getPuntoVenta())
                            .letraComprobante(comprobante.getLetraComprobante())
                            .build())).orElse(null);
        }

        ProveedorMovimientoVinculado proveedorMovimiento(Long proveedorMovimientoId) {
            if (proveedorMovimientoId == null) {
                return null;
            }
            return movimientos.computeIfAbsent(proveedorMovimientoId, key -> getProveedorMovimientoByIdUseCaseProvider.getObject()
                    .getProveedorMovimientoById(key)
                    .map(movimiento -> ProveedorMovimientoVinculado.builder()
                            .proveedorMovimientoId(movimiento.getProveedorMovimientoId())
                            .proveedorId(movimiento.getProveedorId())
                            .nombreBeneficiario(movimiento.getNombreBeneficiario())
                            .comprobanteId(movimiento.getComprobanteId())
                            .fechaComprobante(movimiento.getFechaComprobante())
                            .fechaVencimiento(movimiento.getFechaVencimiento())
                            .prefijo(movimiento.getPrefijo())
                            .numeroComprobante(movimiento.getNumeroComprobante())
                            .netoSinDescuento(movimiento.getNetoSinDescuento())
                            .descuento(movimiento.getDescuento())
                            .neto(movimiento.getNeto())
                            .importe(movimiento.getImporte())
                            .cancelado(movimiento.getCancelado())
                            .fechaContable(movimiento.getFechaContable())
                            .ordenContable(movimiento.getOrdenContable())
                            .concepto(movimiento.getConcepto())
                            .fechaAnulacion(movimiento.getFechaAnulacion())
                            .conCargo(movimiento.getConCargo())
                            .solicitaFactura(movimiento.getSolicitaFactura())
                            .geograficaId(movimiento.getGeograficaId())
                            .build())).orElse(null);
        }

        TrackVinculado track(Long trackId) {
            if (trackId == null) {
                return null;
            }
            return tracks.computeIfAbsent(trackId, key -> getTrackByIdUseCase.getTrackById(key)
                    .map(track -> new TrackVinculado(track.getTrackId(), track.getDescripcion())))
                    .orElse(null);
        }

        private CuentaVinculada toCuenta(BigDecimal numeroCuenta, String nombre, Byte integradora, Integer grado,
                                         BigDecimal grado1, BigDecimal grado2, BigDecimal grado3, BigDecimal grado4,
                                         Integer geograficaId, OffsetDateTime fechaBloqueo, Byte visible,
                                         Long cuentaContableId) {
            return CuentaVinculada.builder()
                    .numeroCuenta(numeroCuenta)
                    .nombre(nombre)
                    .integradora(integradora)
                    .grado(grado)
                    .grado1(grado1)
                    .grado2(grado2)
                    .grado3(grado3)
                    .grado4(grado4)
                    .geograficaId(geograficaId)
                    .fechaBloqueo(fechaBloqueo)
                    .visible(visible)
                    .cuentaContableId(cuentaContableId)
                    .build();
        }
    }
}
