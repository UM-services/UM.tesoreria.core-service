package um.tesoreria.core.hexagonal.contable.asientoIngreso.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;
import um.tesoreria.core.audit.AuditBulkScope;
import um.tesoreria.core.audit.AuditBulkService;
import um.tesoreria.core.audit.BulkContext;
import um.tesoreria.core.hexagonal.contable.contabilidad.application.exception.EjercicioBloqueadoException;
import um.tesoreria.core.hexagonal.contable.asiento.application.exception.AsientoException;
import um.tesoreria.core.hexagonal.contable.asiento.application.service.AsientoService;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.entity.AsientoEntity;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.application.exception.AsientoIngresoException;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.application.exception.AsientoIngresoException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service.AsientoIngresoCatalogo;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service.AsientoIngresoResumenBuilder;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service.FechasContables;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoAccion;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoLinea;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoRegistro;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoResultado;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.ClaveImputacion;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.ClaveSerie;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.CuentaFaltante;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.LineaChequeraPagoAsiento;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.PagoIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.RegenerarAsientoIngresoUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.AsientoIngresoReferenciaRepository;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.ChequeraPagoAsientoEscrituraRepository;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.FacultadPagoCuentaPort;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.IngresoAsientoMapaRepository;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.IngresoItemRepository;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.service.CuentaMovimientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.ItemAsiento;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.Pago;
import um.tesoreria.core.hexagonal.pagos.pago.domain.ports.in.PagoConsultaUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.EjercicioFechas;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByFechaUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Regeneración del asiento de ingreso de una fecha y un tipo de pago. Reproduce
 * {@code clsCtlPagos.regenerarAsientoIngreso} en una sola transacción y con las reglas del legacy:
 * reutiliza el orden contable del mapa {@code ingreso_asiento}, borra el asiento anterior, regenera
 * {@code chequera_pago_asiento} por pago y consolida {@code movcon} sumando el debe/haber por pago
 * más las líneas de {@code ingreso_items}.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class RegenerarAsientoIngresoUseCaseImpl implements RegenerarAsientoIngresoUseCase {

    private static final DateTimeFormatter FECHA_CONCEPTO = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int COMPROBANTE_INGRESO = 3;
    private static final String VINCULO = "Asiento Ingreso";
    private static final int RESERVAS_ORDEN = 3;

    private final IngresoAsientoMapaRepository mapaRepository;
    private final IngresoItemRepository ingresoItemRepository;
    private final ChequeraPagoAsientoEscrituraRepository chequeraPagoAsientoRepository;
    private final PagoConsultaUseCase pagoConsultaUseCase;
    private final ReservarOrdenContableUseCase reservarOrdenContable;
    private final AsientoService asientoService;
    private final CuentaMovimientoService cuentaMovimientoService;
    private final FacultadPagoCuentaPort facultadPagoCuentaPort;
    private final AsientoIngresoReferenciaRepository referenciaRepository;
    private final GetEjercicioByFechaUseCase ejercicioService;
    private final AsientoIngresoCatalogo catalogo;
    private final AsientoIngresoResumenBuilder resumenBuilder;
    private final AuditBulkService auditBulkService;
    private final TransactionOperations transaction;

    @Override
    public AsientoIngresoResultado regenerar(OffsetDateTime fecha, Integer tipoPagoId) {
        OffsetDateTime normalizada = FechasContables.normalizar(fecha);
        validarEjercicio(normalizada);
        List<PagoIngreso> pagos = cargarPagos(normalizada, tipoPagoId);
        // ingreso_items es de sólo lectura y no depende de la regeneración: se lee antes para
        // decidir si hay algo que generar sin reservar un orden.
        List<AsientoIngresoLinea> ingresoItems =
                ingresoItemRepository.findAllByFechaAndTipoPago(normalizada, tipoPagoId);
        boolean sinMovimientos = pagos.isEmpty() && ingresoItems.isEmpty();
        // Las referencias se resuelven antes y en bloque: son lecturas de catálogo y no deben
        // estirar la transacción que bloquea el asiento.
        Map<Integer, BigDecimal> cuentasDebe = sinMovimientos
                ? Map.of()
                : resolverCuentasDebe(pagos, tipoPagoId);
        Map<ClaveSerie, Integer> lectivos = sinMovimientos ? Map.of() : resolverLectivos(pagos);
        Map<ClaveImputacion, BigDecimal> cuentasImputacion = sinMovimientos
                ? Map.of()
                : resolverCuentasImputacion(pagos);

        try {
            return Objects.requireNonNull(transaction.execute(status -> {
                try (AuditBulkScope ignored = auditBulkService.begin(
                        BulkContext.of("asiento-ingreso", null, null, null))) {
                    if (sinMovimientos) {
                        return limpiarSinMovimientos(normalizada, tipoPagoId);
                    }
                    return ejecutar(normalizada, tipoPagoId, pagos, cuentasDebe, lectivos,
                            cuentasImputacion, ingresoItems);
                }
            }));
        } catch (EjercicioBloqueadoException e) {
            throw new AsientoIngresoException(Codigo.EJERCICIO_BLOQUEADO,
                    "El ejercicio de la fecha " + normalizada.toLocalDate() + " está bloqueado");
        }
    }

    private void validarEjercicio(OffsetDateTime fecha) {
        Ejercicio ejercicio = ejercicioService.getEjercicioByFecha(EjercicioFechas.aDia(fecha))
                .orElseThrow(() -> new AsientoIngresoException(Codigo.EJERCICIO_INEXISTENTE,
                        "No hay ejercicio para la fecha " + fecha.toLocalDate()));
        if (ejercicio.getBloqueado() == 1) {
            throw new AsientoIngresoException(Codigo.EJERCICIO_BLOQUEADO,
                    "El ejercicio de la fecha " + fecha.toLocalDate() + " está bloqueado");
        }
    }

    private List<PagoIngreso> cargarPagos(OffsetDateTime fecha, Integer tipoPagoId) {
        return pagoConsultaUseCase.getPagos(tipoPagoId, fecha).stream().map(this::toPago).toList();
    }

    /**
     * El legacy aborta en el primer pago sin cuenta de pago. Se validan todas antes de escribir para
     * informar el problema completo y no dejar nada a medio generar.
     */
    private Map<Integer, BigDecimal> resolverCuentasDebe(List<PagoIngreso> pagos, Integer tipoPagoId) {
        Map<Integer, BigDecimal> cuentas = new LinkedHashMap<>();
        List<Integer> faltantes = new ArrayList<>();
        for (PagoIngreso pago : pagos) {
            Integer facultadId = pago.getFacultadId();
            if (facultadId == null) {
                faltantes.add(null);
                continue;
            }
            if (cuentas.containsKey(facultadId)) {
                continue;
            }
            var cuenta = facultadPagoCuentaPort.findCuentaByFacultadIdAndTipoPagoId(facultadId, tipoPagoId);
            if (cuenta.isEmpty() || cuenta.get() == null) {
                faltantes.add(facultadId);
            } else {
                cuentas.put(facultadId, cuenta.get());
            }
        }
        if (!faltantes.isEmpty()) {
            throw new AsientoIngresoException(Codigo.CUENTA_TIPO_PAGO_FALTANTE,
                    "Falta la cuenta de pago del tipo " + tipoPagoId + " para la(s) facultad(es) " + faltantes);
        }
        return cuentas;
    }

    /**
     * Lectivo de cada serie en dos consultas (vigentes y, sólo para las que falten, reemplazos) en
     * lugar de una búsqueda por pago. Si la serie no está en ninguna tabla, el pago queda sin clave
     * y se resuelve con lectivo 0, igual que el legacy.
     */
    private Map<ClaveSerie, Integer> resolverLectivos(List<PagoIngreso> pagos) {
        Set<ClaveSerie> claves = new LinkedHashSet<>();
        for (PagoIngreso pago : pagos) {
            claves.add(new ClaveSerie(pago.getFacultadId(), pago.getTipoChequeraId(), pago.getChequeraSerieId()));
        }
        Map<ClaveSerie, Integer> lectivos = new HashMap<>(referenciaRepository.findLectivosBySeries(claves));
        Set<ClaveSerie> faltantes = new LinkedHashSet<>(claves);
        faltantes.removeAll(lectivos.keySet());
        if (!faltantes.isEmpty()) {
            lectivos.putAll(referenciaRepository.findLectivosReemplazoBySeries(faltantes));
        }
        return lectivos;
    }

    /** Cuentas de imputación de todas las facultades del día en una sola consulta. */
    private Map<ClaveImputacion, BigDecimal> resolverCuentasImputacion(List<PagoIngreso> pagos) {
        Set<Integer> facultades = new LinkedHashSet<>();
        for (PagoIngreso pago : pagos) {
            facultades.add(pago.getFacultadId());
        }
        return referenciaRepository.findCuentasByFacultades(facultades);
    }

    private AsientoIngresoResultado ejecutar(OffsetDateTime fecha, Integer tipoPagoId,
                                             List<PagoIngreso> pagos, Map<Integer, BigDecimal> cuentasDebe,
                                             Map<ClaveSerie, Integer> lectivos,
                                             Map<ClaveImputacion, BigDecimal> cuentasImputacion,
                                             List<AsientoIngresoLinea> ingresoItems) {
        AsientoIngresoRegistro registro = mapaRepository.findWithLockByFechaAndTipoPago(fecha, tipoPagoId)
                .orElse(null);
        if (registro == null) {
            registro = mapaRepository.create(fecha, tipoPagoId, reservarOrdenLibre(fecha, tipoPagoId));
        } else if (registro.getOrdenContable() == null
                || !ordenDisponible(fecha, tipoPagoId, registro.getOrdenContable())) {
            // El orden reservado por el legacy quedó compartido con una OP/factura: se re-reserva
            // para no pisar ni borrar líneas ajenas.
            log.warn("Orden {} de {} tipo {} ocupado por otro comprobante: se re-reserva",
                    registro.getOrdenContable(), fecha.toLocalDate(), tipoPagoId);
            registro = mapaRepository.updateOrden(registro, reservarOrdenLibre(fecha, tipoPagoId));
        }
        Integer orden = registro.getOrdenContable();

        borrarAsientoPropio(fecha, orden);
        // Las bajas de asiento/movcon quedan encoladas: hay que ejecutarlas antes de insertar las
        // líneas nuevas (Hibernate ordena INSERT antes que DELETE en el mismo flush).
        chequeraPagoAsientoRepository.flush();

        // Un borrado por alcance (día/tipo), en lugar de dos sentencias por pago.
        chequeraPagoAsientoRepository.deleteAllByFechaAndTipoPago(fecha, tipoPagoId);

        Map<String, CuentaFaltante> faltantes = new LinkedHashMap<>();
        List<LineaChequeraPagoAsiento> lineas = new ArrayList<>(pagos.size() * 2);
        for (PagoIngreso pago : pagos) {
            lineas.add(new LineaChequeraPagoAsiento(pago, 1, cuentasDebe.get(pago.getFacultadId()),
                    (byte) 1, pago.getImporte()));

            Integer lectivoId = lectivoId(pago, lectivos);
            BigDecimal cuenta = cuentasImputacion.get(new ClaveImputacion(pago.getFacultadId(),
                    lectivoId, pago.getTipoChequeraId(), pago.getProductoId()));
            if (cuenta != null) {
                lineas.add(new LineaChequeraPagoAsiento(pago, 2, cuenta, (byte) 0, pago.getImporte()));
            } else {
                CuentaFaltante faltante = faltante(pago.getFacultadId(), lectivoId,
                        pago.getTipoChequeraId(), pago.getProductoId());
                faltantes.putIfAbsent(faltante.clave(), faltante);
            }
        }
        chequeraPagoAsientoRepository.createAll(lineas);

        String concepto = "Ingreso " + fecha.format(FECHA_CONCEPTO) + " " + tipoPagoId;
        List<CuentaMovimiento> movimientos = new ArrayList<>();
        for (ItemAsiento item : pagoConsultaUseCase.getItems(tipoPagoId, fecha)) {
            movimientos.add(movimiento(item.getNumeroCuenta(), item.getDebita(), item.getImporte(), concepto));
        }
        for (AsientoIngresoLinea item : ingresoItems) {
            movimientos.add(movimiento(item.getNumeroCuenta(), item.getDebita(), item.getImporte(), concepto));
        }

        List<CuentaFaltante> faltantesLista = List.copyOf(faltantes.values());

        if (movimientos.isEmpty()) {
            mapaRepository.delete(registro);
            log.debug("Asiento ingreso sin movimientos: {} tipo {}", fecha, tipoPagoId);
            return AsientoIngresoResultado.builder()
                    .resumen(resumenBuilder.build(fecha, tipoPagoId, null))
                    .accion(AsientoIngresoAccion.SIN_MOVIMIENTOS)
                    .faltantes(faltantesLista)
                    .build();
        }

        guardarAsiento(fecha, orden, movimientos);
        return AsientoIngresoResultado.builder()
                .resumen(resumenBuilder.build(fecha, tipoPagoId, registro))
                .accion(AsientoIngresoAccion.GENERADO)
                .faltantes(faltantesLista)
                .build();
    }

    /**
     * Sin pagos ni {@code ingreso_items} no hay nada que regenerar: no se reserva orden ni se crea
     * el mapa (el legacy sí gastaba un número). Si ya existía un mapa, se borra su asiento propio
     * y el mapa; si el orden estuviera ocupado por otro comprobante, se deja intacto y sólo se
     * elimina el mapa, que quedó apuntando a un asiento que no es de ingreso.
     */
    private AsientoIngresoResultado limpiarSinMovimientos(OffsetDateTime fecha, Integer tipoPagoId) {
        AsientoIngresoRegistro registro = mapaRepository.findWithLockByFechaAndTipoPago(fecha, tipoPagoId)
                .orElse(null);
        if (registro != null) {
            Integer orden = registro.getOrdenContable();
            if (orden != null && sinLineasAjenas(fecha, orden)) {
                borrarAsientoPropio(fecha, orden);
            } else if (orden != null) {
                log.warn("Asiento ingreso: el mapa de {} tipo {} apunta al orden {} ocupado por "
                                + "otro comprobante; se elimina sólo el mapa",
                        fecha.toLocalDate(), tipoPagoId, orden);
            }
            mapaRepository.delete(registro);
        }
        // Igual que el camino con movimientos, se limpian líneas huérfanas de una regeneración
        // anterior (pagos eliminados). La tabla es derivada de los pagos del día/tipo.
        chequeraPagoAsientoRepository.deleteAllByFechaAndTipoPago(fecha, tipoPagoId);
        log.debug("Asiento ingreso sin movimientos: {} tipo {}", fecha, tipoPagoId);
        return AsientoIngresoResultado.builder()
                .resumen(resumenBuilder.build(fecha, tipoPagoId, null))
                .accion(AsientoIngresoAccion.SIN_MOVIMIENTOS)
                .faltantes(List.of())
                .build();
    }

    /**
     * Un orden recién reservado puede quedar ocupado si el legacy calculó el mismo número entre la
     * reserva y la escritura. Se re-reserva de forma acotada: la regeneración no debe abortar por
     * una carrera que se resuelve sola con el siguiente número.
     */
    private Integer reservarOrdenLibre(OffsetDateTime fecha, Integer tipoPagoId) {
        for (int intento = 1; intento <= RESERVAS_ORDEN; intento++) {
            Integer candidato = reservarOrdenContable.reservar(fecha);
            if (ordenDisponible(fecha, tipoPagoId, candidato)) {
                return candidato;
            }
            log.warn("Asiento ingreso: el orden {} reservado para {} tipo {} ya está ocupado; "
                            + "se re-reserva (intento {}/{})", candidato, fecha.toLocalDate(),
                    tipoPagoId, intento, RESERVAS_ORDEN);
        }
        throw new AsientoIngresoException(Codigo.REGENERACION_FALLIDA,
                "No se pudo reservar un orden libre para " + fecha.toLocalDate()
                        + " tipo " + tipoPagoId);
    }

    /**
     * Guarda la cabecera y las líneas con la misma secuencia que el flujo legacy de ingreso.
     * No se usa {@code ContabilidadService.saveAsiento} porque su {@code deleteAsientoDesde}
     * final borra la cabecera recién creada (el legacy de ingreso no la borra).
     */
    private void guardarAsiento(OffsetDateTime fecha, Integer orden, List<CuentaMovimiento> movimientos) {
        asientoService.add(new AsientoEntity(null, fecha, orden, VINCULO, null, null, null, null));
        int item = 0;
        for (CuentaMovimiento movimiento : movimientos) {
            movimiento.setFechaContable(fecha);
            movimiento.setOrdenContable(orden);
            movimiento.setItem(++item);
            cuentaMovimientoService.createCuentaMovimiento(movimiento);
        }
    }

    /** El orden del mapa se puede reutilizar sólo si sigue siendo de este ingreso y de nadie más. */
    private boolean ordenDisponible(OffsetDateTime fecha, Integer tipoPagoId, Integer orden) {
        if (mapaRepository.existsOtherByFechaAndOrden(fecha, orden, tipoPagoId)) {
            return false;
        }
        try {
            AsientoEntity asiento = asientoService.findByAsiento(fecha, orden);
            if (!VINCULO.equals(asiento.getVinculo())) {
                return false;
            }
        } catch (AsientoException ignored) {
            // Sin cabecera: puede ser un mapa de un intento anterior sin movimientos.
        }
        return cuentaMovimientoService.findAllByAsiento(fecha, orden, 0, 2).stream()
                .allMatch(this::esLineaIngreso);
    }

    /**
     * Borra sólo las líneas del ingreso. Si el orden tuviera líneas de otro comprobante no se
     * borra nada: se aborta para no destruir un asiento ajeno.
     */
    private void borrarAsientoPropio(OffsetDateTime fecha, Integer orden) {
        List<CuentaMovimiento> movimientos = cuentaMovimientoService.findAllByAsiento(fecha, orden, 0, 2);
        boolean hayAjenos = movimientos.stream().anyMatch(movimiento -> !esLineaIngreso(movimiento));
        if (hayAjenos) {
            throw new AsientoIngresoException(Codigo.REGENERACION_FALLIDA,
                    "El orden " + orden + " de la fecha " + fecha.toLocalDate()
                            + " tiene líneas de otro comprobante; no se puede regenerar el ingreso");
        }
        if (!movimientos.isEmpty()) {
            cuentaMovimientoService.deleteAllByCuentaMovimientoIdIn(movimientos.stream()
                    .map(CuentaMovimiento::getCuentaMovimientoId)
                    .toList());
        }
        try {
            asientoService.deleteByAsientoId(asientoService.findByAsiento(fecha, orden).getAsientoId());
        } catch (AsientoException ignored) {
            // Sin cabecera: nada que borrar.
        }
    }

    private boolean esLineaIngreso(CuentaMovimiento movimiento) {
        return movimiento.getComprobanteId() != null && movimiento.getComprobanteId() == COMPROBANTE_INGRESO;
    }

    /** Sin líneas de otro comprobante: el asiento (si existe) es del ingreso y se puede borrar. */
    private boolean sinLineasAjenas(OffsetDateTime fecha, Integer orden) {
        return cuentaMovimientoService.findAllByAsiento(fecha, orden, 0, 2).stream()
                .allMatch(this::esLineaIngreso);
    }

    private PagoIngreso toPago(Pago pago) {
        return PagoIngreso.builder()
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
                .build();
    }

    /**
     * El legacy guarda en {@code chequera_pago_asiento.fecha} el día contable
     * ({@code DateValue(pago.fecha)}), no el timestamp. Mercado Pago trae pagos con hora
     * (00:03:20) y, sin truncar, {@code getItems} —que filtra por medianoche exacta— no los ve.
     */
    private static OffsetDateTime diaContable(OffsetDateTime fecha) {
        if (fecha == null) {
            return null;
        }
        return fecha.toLocalDate().atStartOfDay().atOffset(fecha.getOffset());
    }

    private Integer lectivoId(PagoIngreso pago, Map<ClaveSerie, Integer> lectivos) {
        // Serie y reemplazo ausentes: el legacy sigue con lectivo 0 y lo informa como faltante.
        return lectivos.getOrDefault(new ClaveSerie(pago.getFacultadId(), pago.getTipoChequeraId(),
                pago.getChequeraSerieId()), 0);
    }

    private CuentaFaltante faltante(Integer facultadId, Integer lectivoId, Integer tipoChequeraId,
                                    Integer productoId) {
        var tipoChequera = catalogo.tipoChequera(tipoChequeraId);
        Integer geograficaId = tipoChequera == null ? null : tipoChequera.geograficaId();
        return CuentaFaltante.builder()
                .facultadId(facultadId)
                .facultadNombre(catalogo.facultadNombre(facultadId))
                .lectivoId(lectivoId)
                .lectivoNombre(catalogo.lectivoNombre(lectivoId))
                .tipoChequeraId(tipoChequeraId)
                .tipoChequeraNombre(tipoChequera == null ? null : tipoChequera.nombre())
                .productoId(productoId)
                .productoNombre(catalogo.productoNombre(productoId))
                .geograficaId(geograficaId)
                .geograficaNombre(catalogo.geograficaNombre(geograficaId))
                .build();
    }

    private static CuentaMovimiento movimiento(BigDecimal numeroCuenta, Byte debita, BigDecimal importe,
                                               String concepto) {
        return CuentaMovimiento.builder()
                .numeroCuenta(numeroCuenta)
                .debita(debita)
                .comprobanteId(COMPROBANTE_INGRESO)
                .concepto(concepto)
                .importe(importe == null ? BigDecimal.ZERO : importe)
                .build();
    }

}
