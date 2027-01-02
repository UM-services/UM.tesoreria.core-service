package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedorByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorMovimientoIdsByProveedorArticuloIdsUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorArticulosByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.FacturaPendienteMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.MovimientoArticulo;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.MovimientoComprobante;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.MovimientoCuenta;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.MovimientoGeografica;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.MovimientoProveedor;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.PagoAplicado;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.entity.ProveedorMovimientoEntity;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.mapper.ProveedorMovimientoMapper;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.repository.JpaProveedorMovimientoRepository;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.GetClavesMovimientoContableUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregasAjusteCostoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdFacturaUseCase;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaProveedorMovimientoRepositoryAdapter implements ProveedorMovimientoRepository {

    private static final OffsetDateTime FECHA_CORTE_AJUSTE_COSTO =
            OffsetDateTime.of(2023, 3, 1, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final Integer COMPROBANTE_ORDEN_PAGO = 6;

    private final JpaProveedorMovimientoRepository jpaProveedorMovimientoRepository;
    private final ProveedorMovimientoMapper proveedorMovimientoMapper;
    private final GetProveedorPagosByProveedorMovimientoIdFacturaUseCase getProveedorPagosByFactura;
    private final GetEntregasAjusteCostoUseCase getEntregasAjusteCostoUseCase;
    private final GetProveedorMovimientoIdsByProveedorArticuloIdsUseCase getProveedorMovimientoIdsByProveedorArticuloIdsUseCase;
    private final GetClavesMovimientoContableUseCase getClavesMovimientoContableUseCase;
    private final GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    private final GetProveedorByIdUseCase getProveedorByIdUseCase;
    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    private final GetProveedorArticulosByProveedorMovimientoIdUseCase getProveedorArticulosByProveedorMovimientoIdUseCase;

    private ProveedorMovimiento map(ProveedorMovimientoEntity entity) {
        ProveedorMovimiento domain = proveedorMovimientoMapper.toDomainModel(entity);
        if (domain == null || domain.getProveedorMovimientoId() == null) {
            return domain;
        }
        enrichment(domain);
        java.util.List<PagoAplicado> pagos = new java.util.ArrayList<>();
        for (var pago : getProveedorPagosByFactura
                .getProveedorPagosByFactura(domain.getProveedorMovimientoId())) {
            ProveedorMovimiento orden = pago.proveedorMovimientoIdPago() == null ? null
                    : jpaProveedorMovimientoRepository.findByProveedorMovimientoId(pago.proveedorMovimientoIdPago())
                            .map(ordenEntity -> {
                                ProveedorMovimiento referencia = proveedorMovimientoMapper.toDomainModel(ordenEntity);
                                enrichComprobante(referencia);
                                return referencia;
                            }).orElse(null);
            PagoAplicado.OrdenPagoResumen resumen = orden == null ? null
                    : new PagoAplicado.OrdenPagoResumen(
                            orden.getProveedorMovimientoId(),
                            orden.getProveedorId(),
                            orden.getNombreBeneficiario(),
                            orden.getComprobanteId(),
                            orden.getComprobante() != null ? orden.getComprobante().getDescripcion() : "",
                            orden.getFechaComprobante(),
                            orden.getPrefijo(),
                            orden.getNumeroComprobante(),
                            orden.getImporte(),
                            orden.getCancelado(),
                            orden.getFechaAnulacion());
            pagos.add(PagoAplicado.builder()
                    .proveedorPagoId(pago.proveedorPagoId())
                    .proveedorMovimientoIdPago(pago.proveedorMovimientoIdPago())
                    .proveedorMovimientoIdFactura(pago.proveedorMovimientoIdFactura())
                    .importeAplicado(pago.importeAplicado())
                    .fechaPago(pago.fechaPago())
                    .trazaContable(pago.trazaContable())
                    .created(pago.created())
                    .updated(pago.updated())
                    .ordenPago(resumen)
                    .build());
        }
        domain.setOrdenPagos(pagos);
        return domain;
    }

    private void enrichComprobante(ProveedorMovimiento domain) {
        if (domain == null || domain.getComprobanteId() == null) {
            return;
        }
        getComprobanteByIdUseCase.getComprobanteById(domain.getComprobanteId())
                .ifPresent(c -> domain.setComprobante(MovimientoComprobante.builder()
                        .comprobanteId(c.getComprobanteId())
                        .descripcion(c.getDescripcion())
                        .tipoTransaccionId(c.getTipoTransaccionId())
                        .ordenPago(c.getOrdenPago())
                        .aplicaPendiente(c.getAplicaPendiente())
                        .cuentaCorriente(c.getCuentaCorriente())
                        .debita(c.getDebita())
                        .diasVigencia(c.getDiasVigencia())
                        .facturacionElectronica(c.getFacturacionElectronica())
                        .comprobanteAfipId(c.getComprobanteAfipId())
                        .puntoVenta(c.getPuntoVenta())
                        .letraComprobante(c.getLetraComprobante())
                        .build()));
    }

    private void enrichment(ProveedorMovimiento domain) {
        enrichComprobante(domain);
        if (domain.getProveedorId() != null) {
            getProveedorByIdUseCase.getProveedorById(domain.getProveedorId())
                    .ifPresent(p -> {
                        MovimientoCuenta cuenta = null;
                        var c = p.getCuenta();
                        if (c != null) {
                            cuenta = MovimientoCuenta.builder()
                                    .numeroCuenta(c.getNumeroCuenta())
                                    .nombre(c.getNombre())
                                    .integradora(c.getIntegradora())
                                    .grado(c.getGrado())
                                    .grado1(c.getGrado1())
                                    .grado2(c.getGrado2())
                                    .grado3(c.getGrado3())
                                    .grado4(c.getGrado4())
                                    .geograficaId(c.getGeograficaId())
                                    .fechaBloqueo(c.getFechaBloqueo())
                                    .visible(c.getVisible())
                                    .cuentaContableId(c.getCuentaContableId())
                                    .created(c.getCreated())
                                    .updated(c.getUpdated())
                                    .build();
                        }
                        domain.setProveedor(MovimientoProveedor.builder()
                                .proveedorId(p.getProveedorId())
                                .cuit(p.getCuit())
                                .nombreFantasia(p.getNombreFantasia())
                                .razonSocial(p.getRazonSocial())
                                .ordenCheque(p.getOrdenCheque())
                                .domicilio(p.getDomicilio())
                                .telefono(p.getTelefono())
                                .fax(p.getFax())
                                .celular(p.getCelular())
                                .email(p.getEmail())
                                .emailInterno(p.getEmailInterno())
                                .numeroCuenta(p.getNumeroCuenta())
                                .habilitado(p.getHabilitado())
                                .cbu(p.getCbu())
                                .cuenta(cuenta)
                                .build());
                    });
        }
        if (domain.getGeograficaId() != null) {
            getGeograficaByIdUseCase.getGeograficaById(domain.getGeograficaId())
                    .ifPresent(g -> domain.setGeografica(MovimientoGeografica.builder()
                            .geograficaId(g.getGeograficaId())
                            .nombre(g.getNombre())
                            .sinChequera(g.getSinChequera())
                            .build()));
        }
        domain.setProveedorArticulos(getProveedorArticulosByProveedorMovimientoIdUseCase
                .getProveedorArticulosByProveedorMovimientoId(domain.getProveedorMovimientoId(), false).stream()
                .map(a -> MovimientoArticulo.builder()
                        .proveedorArticuloId(a.getProveedorArticuloId())
                        .proveedorMovimientoId(a.getProveedorMovimientoId())
                        .orden(a.getOrden())
                        .articuloId(a.getArticuloId())
                        .cantidad(a.getCantidad())
                        .concepto(a.getConcepto())
                        .precioUnitario(a.getPrecioUnitario())
                        .precioFinal(a.getPrecioFinal())
                        .entregado(a.getEntregado())
                        .asignado(a.getAsignado())
                        .build())
                .toList());
    }

    @Override
    public Optional<ProveedorMovimiento> findById(Long proveedorMovimientoId) {
        return jpaProveedorMovimientoRepository.findByProveedorMovimientoId(proveedorMovimientoId)
                .map(this::map);
    }

    @Override
    public ProveedorMovimiento save(ProveedorMovimiento proveedorMovimiento) {
        ProveedorMovimientoEntity entity = proveedorMovimientoMapper.toEntity(proveedorMovimiento);
        ProveedorMovimientoEntity saved = jpaProveedorMovimientoRepository.save(entity);
        return proveedorMovimientoMapper.toDomainModel(saved);
    }

    @Override
    public void deleteById(Long proveedorMovimientoId) {
        jpaProveedorMovimientoRepository.deleteByProveedorMovimientoId(proveedorMovimientoId);
    }

    @Override
    public void delete(ProveedorMovimiento proveedorMovimiento) {
        jpaProveedorMovimientoRepository.delete(proveedorMovimientoMapper.toEntity(proveedorMovimiento));
    }

    @Override
    public List<ProveedorMovimiento> findAllByComprobanteIdAndFechaComprobanteBetween(
            Integer comprobanteId, OffsetDateTime fechaInicio, OffsetDateTime fechaFinal) {
        return jpaProveedorMovimientoRepository
                .findAllByComprobanteIdAndFechaComprobanteBetween(comprobanteId, fechaInicio, fechaFinal)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> findAllByIds(List<Long> proveedorMovimientoIds) {
        return jpaProveedorMovimientoRepository
                .findAllByProveedorMovimientoIdIn(proveedorMovimientoIds, null)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> lockAllByIds(List<Long> proveedorMovimientoIds) {
        return jpaProveedorMovimientoRepository
                .readAllByProveedorMovimientoIdInOrderByProveedorMovimientoIdAsc(proveedorMovimientoIds)
                .stream()
                .map(proveedorMovimientoMapper::toDomainModel)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> findAllByIdsSortedByFechaComprobanteDesc(List<Long> proveedorMovimientoIds) {
        return jpaProveedorMovimientoRepository
                .findAllByProveedorMovimientoIdIn(proveedorMovimientoIds,
                        Sort.by("fechaComprobante").descending()
                                .and(Sort.by("prefijo").ascending())
                                .and(Sort.by("numeroComprobante").ascending()))
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> findAllByComprobanteIdAndPrefijoAndFechaAnulacionNotNull(
            Integer comprobanteId, Integer prefijo) {
        return jpaProveedorMovimientoRepository
                .findAllByComprobanteIdAndPrefijoAndFechaAnulacionNotNull(comprobanteId, prefijo)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> findAllByComprobanteIdAndPrefijoAndNetoSinDescuentoAndNombreBeneficiarioStartingWithAndConceptoStartingWith(
            Integer comprobanteId, Integer prefijo, BigDecimal netoSinDescuento,
            String nombreBeneficiario, String concepto) {
        return jpaProveedorMovimientoRepository
                .findAllByComprobanteIdAndPrefijoAndNetoSinDescuentoAndNombreBeneficiarioStartingWithAndConceptoStartingWith(
                        comprobanteId, prefijo, netoSinDescuento, nombreBeneficiario, concepto)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> findAllByProveedorId(Integer proveedorId) {
        return jpaProveedorMovimientoRepository.findAllByProveedorId(proveedorId)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> findAllByProveedorIdAndGeograficaId(Integer proveedorId, Integer geograficaId) {
        return jpaProveedorMovimientoRepository.findAllByProveedorIdAndGeograficaId(proveedorId, geograficaId)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> findAllByProveedorIdAndFechaComprobanteBetween(
            Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta) {
        return jpaProveedorMovimientoRepository
                .findAllByProveedorIdAndFechaComprobanteBetween(proveedorId, desde, hasta)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> findAllByProveedorIdAndFechaComprobanteBetweenAndGeograficaId(
            Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta, Integer geograficaId) {
        return jpaProveedorMovimientoRepository
                .findAllByProveedorIdAndFechaComprobanteBetweenAndGeograficaId(
                        proveedorId, desde, hasta, geograficaId)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> findAllByProveedorIdAndFechaComprobanteBetweenAndComprobanteIdInAndFechaAnulacionIsNull(
            Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta, List<Integer> comprobanteIds) {
        return jpaProveedorMovimientoRepository
                .findAllByProveedorIdAndFechaComprobanteBetweenAndComprobanteIdInAndFechaAnulacionIsNull(
                        proveedorId, desde, hasta, comprobanteIds)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> findAllByProveedorIdAndFechaComprobanteBetweenAndComprobanteIdInAndGeograficaIdAndFechaAnulacionIsNull(
            Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta,
            List<Integer> comprobanteIds, Integer geograficaId) {
        return jpaProveedorMovimientoRepository
                .findAllByProveedorIdAndFechaComprobanteBetweenAndComprobanteIdInAndGeograficaIdAndFechaAnulacionIsNull(
                        proveedorId, desde, hasta, comprobanteIds, geograficaId)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorMovimiento> findAllByFechaComprobanteBetweenAndFechaAnulacionIsNullAndComprobanteIdNot(
            OffsetDateTime fechaDesde, OffsetDateTime fechaHasta, Integer comprobanteId) {
        return jpaProveedorMovimientoRepository
                .findAllByFechaComprobanteBetweenAndFechaAnulacionIsNullAndComprobanteIdNotOrderByNombreBeneficiario(
                        fechaDesde, fechaHasta, comprobanteId)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<ProveedorMovimiento> findByPrefijoAndNumeroComprobanteAndComprobanteIdIn(
            Integer prefijo, Long numeroComprobante, List<Integer> comprobanteIds) {
        return jpaProveedorMovimientoRepository
                .findByPrefijoAndNumeroComprobanteAndComprobanteIdIn(prefijo, numeroComprobante, comprobanteIds)
                .map(this::map);
    }

    @Override
    public Optional<ProveedorMovimiento> findByProveedorIdAndComprobanteIdAndPrefijoAndNumeroComprobante(
            Integer proveedorId, Integer comprobanteId, Integer prefijo, Long numeroComprobante) {
        return jpaProveedorMovimientoRepository
                .findFirstByProveedorIdAndComprobanteIdAndPrefijoAndNumeroComprobante(
                        proveedorId, comprobanteId, prefijo, numeroComprobante)
                .map(this::map);
    }

    @Override
    public Optional<ProveedorMovimiento> findTopByPrefijoAndComprobanteIdInOrderByNumeroComprobanteDesc(
            Integer prefijo, List<Integer> comprobanteIds) {
        return jpaProveedorMovimientoRepository
                .findTopByPrefijoAndComprobanteIdInOrderByNumeroComprobanteDesc(prefijo, comprobanteIds)
                .map(this::map);
    }

    @Override
    public List<Long> findDistinctProveedorMovimientoIdsForCostAdjustment() {
        var entregas = getEntregasAjusteCostoUseCase.getEntregasAjusteCosto(FECHA_CORTE_AJUSTE_COSTO);
        if (entregas.isEmpty()) {
            return List.of();
        }
        Map<OffsetDateTime, Set<Integer>> clavesContables =
                getClavesMovimientoContableUseCase.getClavesDesde(FECHA_CORTE_AJUSTE_COSTO);
        Set<Long> articuloIds = new HashSet<>();
        for (var entrega : entregas) {
            if (clavesContables.getOrDefault(entrega.fechaContable(), Set.of()).contains(entrega.ordenContable())) {
                articuloIds.add(entrega.proveedorArticuloId());
            }
        }
        if (articuloIds.isEmpty()) {
            return List.of();
        }
        Map<Long, Long> movimientoByArticulo =
                getProveedorMovimientoIdsByProveedorArticuloIdsUseCase
                        .getProveedorMovimientoIdsByProveedorArticuloIds(articuloIds);
        if (movimientoByArticulo.isEmpty()) {
            return List.of();
        }
        Map<Long, OffsetDateTime> fechasMovimiento =
                jpaProveedorMovimientoRepository.findFechasComprobanteDesde(FECHA_CORTE_AJUSTE_COSTO);
        Set<Long> ids = new TreeSet<>();
        for (var entrega : entregas) {
            Long movimientoId = movimientoByArticulo.get(entrega.proveedorArticuloId());
            if (movimientoId == null) continue;
            OffsetDateTime fechaComprobante = fechasMovimiento.get(movimientoId);
            if (fechaComprobante != null && !fechaComprobante.isEqual(entrega.fechaContable())) {
                ids.add(movimientoId);
            }
        }
        return List.copyOf(ids);
    }

    @Override
    public List<FacturaPendienteMovimiento> findForFacturaPendiente(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta) {
        return jpaProveedorMovimientoRepository.findForFacturaPendiente(fechaDesde, fechaHasta);
    }

    @Override
    public List<Long> findOrdenPagoIds(OffsetDateTime fechaDesde,
                                       OffsetDateTime fechaHasta,
                                       OffsetDateTime desde,
                                       OffsetDateTime hastaExclusivo,
                                       Integer geograficaId,
                                       Integer proveedorId) {
        return jpaProveedorMovimientoRepository.findOrdenPagoIds(
                fechaDesde, fechaHasta, desde, hastaExclusivo, geograficaId, proveedorId);
    }

    @Override
    public List<ProveedorMovimientoOrdenPago> findOrdenesPago(List<Long> proveedorMovimientoIds,
                                                              String texto,
                                                              List<Long> idsPorTitular) {
        return jpaProveedorMovimientoRepository.findOrdenesPago(proveedorMovimientoIds, texto, idsPorTitular);
    }

    @Override
    public Optional<ProveedorMovimientoOrdenPago> findOrdenPagoById(Long proveedorMovimientoId) {
        return jpaProveedorMovimientoRepository
                .findByProveedorMovimientoIdAndComprobanteId(proveedorMovimientoId, COMPROBANTE_ORDEN_PAGO)
                .map(JpaProveedorMovimientoRepositoryAdapter::toOrdenPago);
    }

    @Override
    public Optional<ProveedorMovimientoOrdenPago> updateOrdenPagoDatos(Long proveedorMovimientoId,
                                                                       String nombreBeneficiario,
                                                                       String concepto) {
        return jpaProveedorMovimientoRepository
                .findByProveedorMovimientoIdAndComprobanteId(proveedorMovimientoId, COMPROBANTE_ORDEN_PAGO)
                .map(entity -> {
                    if (Objects.equals(entity.getNombreBeneficiario(), nombreBeneficiario)
                            && Objects.equals(entity.getConcepto(), concepto)) {
                        return toOrdenPago(entity);
                    }
                    entity.setNombreBeneficiario(nombreBeneficiario);
                    entity.setConcepto(concepto);
                    return toOrdenPago(jpaProveedorMovimientoRepository.saveAndFlush(entity));
                });
    }

    private static ProveedorMovimientoOrdenPago toOrdenPago(ProveedorMovimientoEntity entity) {
        return new ProveedorMovimientoOrdenPago(
                entity.getProveedorMovimientoId(),
                entity.getPrefijo(),
                entity.getNumeroComprobante(),
                entity.getProveedorId(),
                entity.getNombreBeneficiario(),
                entity.getConcepto(),
                entity.getFechaComprobante(),
                entity.getImporte(),
                entity.getFechaAnulacion(),
                entity.getGeograficaId());
    }

    @Override
    public Optional<Integer> findMaxOrdenContableByFecha(OffsetDateTime fechaContable) {
        return jpaProveedorMovimientoRepository.findFirstByFechaContableOrderByOrdenContableDesc(fechaContable)
                .map(entity -> entity.getOrdenContable());
    }

}