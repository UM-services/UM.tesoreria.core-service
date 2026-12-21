package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.ChequeraSerieEstadoException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.AlternativaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ChequeraSerieEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.CuotaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.CuotaPagoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.DebitoChequeraEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.DebitoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.EstadoChequera;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.EstadoCuota;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.PagoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.PersonaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ProductoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.GetEstadoChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.EstadoChequeraGateway;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.TipoImpresionNombrePort;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Supplier;

/**
 * Arma el {@link EstadoChequera} que consumen {@code report-service} (PDF "Estado de Chequera") y el frontend.
 * <p>
 * Es el armado de datos que antes hacía {@code FormulariosToPdfService.generateEstadoChequeraPdf}
 * en este servicio (el dibujo del PDF pasó a {@code report-service}), con las mismas reglas:
 * <ul>
 *   <li>Los productos salen ordenados por {@code productoId} ascendente (Matrícula antes que Arancel).</li>
 *   <li>Los subtotales de cada producto se calculan con las cuotas de la alternativa pedida:
 *       {@code chequera_total} es global y no distingue alternativas (una alternativa en $0
 *       mostraba el total de la otra).</li>
 *   <li>El título de la cuota ("Arancel Mensual") y la cantidad de cuotas salen de {@code chequera_alternativa};
 *       si no existe se usa el nombre del producto y la cantidad de cuotas recibidas.</li>
 *   <li>De cada cuota se toma su primer pago ({@code chequera_pago}), que puede no existir.</li>
 *   <li>Los datos del encabezado (facultad, titular, lectivo, tipo de arancel, tipo de impresión) son
 *       opcionales: si falta alguno queda en {@code null}. La chequera y su tipo son obligatorios.</li>
 *   <li>Se traen los débitos de TODOS los tipos de la chequera (VISA + Directo), no uno solo; cada uno
 *       lleva su {@code tipoDebito} (nombre de {@code debito_tipo}) para distinguirlos.</li>
 *   <li>Cada cuota lleva su {@link EstadoCuota} y cada producto su {@code deuda} ({@code total - pagado}):
 *       los cálculos se hacen acá para que el PDF y la pantalla muestren lo mismo.</li>
 *   <li>El importe de cada débito se toma de la cuota correspondiente ({@code productoId}, {@code alternativaId},
 *       {@code cuotaId}); {@code Debito} no tiene un importe propio mapeado.</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class GetEstadoChequeraUseCaseImpl implements GetEstadoChequeraUseCase {

    private final EstadoChequeraGateway gateway;
    private final TipoImpresionNombrePort tipoImpresionService;
    private final Clock clock;

    @Override
    public EstadoChequera getEstadoChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                            Integer alternativaId) {
        log.debug("Processing GetEstadoChequeraUseCaseImpl.getEstadoChequera");
        ChequeraSerieEstado serie = gateway.findSerie(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new ChequeraSerieEstadoException(facultadId, tipoChequeraId, chequeraSerieId));

        String facultadNombre = safeLookup(() -> gateway.findFacultadNombre(serie.getFacultadId()),
                "Facultad {} no encontrada para el estado de chequera", serie.getFacultadId());
        String tipoChequeraNombre = gateway.findTipoChequeraNombre(serie.getTipoChequeraId());
        PersonaEstado persona = safeLookup(
                () -> gateway.findPersona(serie.getPersonaId(), serie.getDocumentoId()),
                "Persona {} no encontrada para el estado de chequera", serie.getPersonaId());
        String lectivoNombre = safeLookup(() -> gateway.findLectivoNombre(serie.getLectivoId()),
                "Lectivo {} no encontrado para el estado de chequera", serie.getLectivoId());
        String arancelTipoDescripcion = safeLookup(
                () -> gateway.findArancelTipoDescripcion(serie.getArancelTipoId()),
                "Tipo de arancel {} no encontrado para el estado de chequera", serie.getArancelTipoId());
        String tipoImpresionNombre = safeLookup(
                () -> tipoImpresionService.findNombreByTipoImpresionId(serie.getTipoImpresionId()),
                "Tipo de impresión {} no encontrado para el estado de chequera", serie.getTipoImpresionId());

        List<CuotaPagoEstado> cuotaPagos = gateway.findCuotaPagos(facultadId, tipoChequeraId, chequeraSerieId,
                alternativaId);

        // TreeMap: orden ascendente de productoId, en la práctica deja Matrícula antes que Arancel.
        Map<Integer, List<CuotaPagoEstado>> porProducto = new TreeMap<>();
        for (CuotaPagoEstado cuota : cuotaPagos) {
            porProducto.computeIfAbsent(cuota.getProductoId(), k -> new ArrayList<>()).add(cuota);
        }

        List<ProductoEstado> productos = new ArrayList<>();
        for (Map.Entry<Integer, List<CuotaPagoEstado>> entry : porProducto.entrySet()) {
            productos.add(toProducto(facultadId, tipoChequeraId, chequeraSerieId, alternativaId,
                    entry.getKey(), entry.getValue()));
        }

        List<DebitoEstado> debitos = new ArrayList<>();
        for (DebitoChequeraEstado debito : gateway.findDebitos(facultadId, tipoChequeraId, chequeraSerieId)) {
            debitos.add(toDebito(debito, cuotaPagos));
        }

        return new EstadoChequera(
                serie.getFacultadId(),
                facultadNombre,
                serie.getTipoChequeraId(),
                tipoChequeraNombre,
                serie.getChequeraSerieId(),
                serie.getPersonaId(),
                persona == null ? null : persona.getApellido(),
                persona == null ? null : persona.getNombre(),
                arancelTipoDescripcion,
                lectivoNombre,
                serie.getBecaPorcentaje(),
                tipoImpresionNombre,
                alternativaId,
                serie.getHpum() != null && serie.getHpum() != 0,
                productos,
                debitos);
    }

    private <T> T safeLookup(Supplier<Optional<T>> lookup, String message, Object argument) {
        try {
            return lookup.get().orElse(null);
        } catch (RuntimeException e) {
            log.debug(message, argument);
            return null;
        }
    }

    private ProductoEstado toProducto(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                      Integer alternativaId, Integer productoId, List<CuotaPagoEstado> cuotas) {
        String nombre = cuotas.get(0).getProductoNombre() != null
                ? cuotas.get(0).getProductoNombre()
                : "Producto " + productoId;

        // chequera_alternativa: título de la cuota (ej. "Arancel Mensual") y cantidad total de cuotas
        String tituloCuota = nombre;
        Integer totalCuotas = cuotas.size();
        try {
            AlternativaEstado alternativa = gateway.findAlternativa(facultadId, tipoChequeraId,
                    chequeraSerieId, productoId, alternativaId).orElse(null);
            if (alternativa != null) {
                tituloCuota = alternativa.getTitulo();
                totalCuotas = alternativa.getCuotas();
            }
        } catch (Exception e) {
            log.debug("Alternativa {} del producto {} no encontrada para el estado de chequera", alternativaId, productoId);
        }

        // chequera_total es global por producto, no por alternativa: con una alternativa en $0
        // (preuniversitario/beca) mostraba $150.000 de total y pagado. El estado se calcula con
        // las cuotas de la alternativa pedida, que es lo que el PDF realmente lista.
        BigDecimal total = cuotas.stream()
                .map(cuota -> cuota.getImporte1() == null ? BigDecimal.ZERO : cuota.getImporte1())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pagado = cuotas.stream()
                .map(this::primeroPago)
                .filter(Objects::nonNull)
                .map(pago -> pago.getImporte() == null ? BigDecimal.ZERO : pago.getImporte())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ProductoEstado(productoId, nombre, tituloCuota, totalCuotas, total, pagado, total.subtract(pagado),
                cuotas.stream().map(this::toCuota).toList());
    }

    private PagoEstado primeroPago(CuotaPagoEstado cuota) {
        return cuota.getPagos() == null || cuota.getPagos().isEmpty()
                ? null
                : cuota.getPagos().get(0);
    }

    private CuotaEstado toCuota(CuotaPagoEstado cuota) {
        // chequera_pago es un LEFT JOIN: la cuota puede no tener pagos todavía.
        PagoEstado pago = primeroPago(cuota);

        // El primer vencimiento es una fecha contractual: se conserva su día calendario, sin convertir el huso horario.
        LocalDate primerVencimiento = cuota.getVencimiento1() != null ? cuota.getVencimiento1().toLocalDate() : null;
        LocalDate fechaPago = pago != null && pago.getFecha() != null
                ? pago.getFecha().withOffsetSameInstant(ZoneOffset.UTC).toLocalDate()
                : null;

        return new CuotaEstado(
                cuota.getCuotaId(),
                cuota.getMes(),
                cuota.getAnho(),
                primerVencimiento,
                cuota.getImporte1() != null ? cuota.getImporte1() : BigDecimal.ZERO,
                pago != null ? pago.getOrden() : null,
                fechaPago,
                pago != null ? pago.getImporte() : null,
                pago != null ? pago.getArchivo() : null,
                estadoCuota(cuota, primerVencimiento));
    }

    private EstadoCuota estadoCuota(CuotaPagoEstado cuota, LocalDate primerVencimiento) {
        if (esUno(cuota.getBaja())) return EstadoCuota.BAJA;
        if (esUno(cuota.getCompensada())) return EstadoCuota.COMPENSADA;
        if (esUno(cuota.getPagado())) return EstadoCuota.PAGADA;
        if (cuota.getImporte1() == null || cuota.getImporte1().signum() == 0) return EstadoCuota.A_DEFINIR;
        // "Hoy" es el día calendario argentino (no UTC); el vencimiento conserva su día, sin convertir el huso horario.
        LocalDate hoy = LocalDate.now(clock);
        if (primerVencimiento != null && primerVencimiento.isBefore(hoy)) return EstadoCuota.VENCIDA;
        return EstadoCuota.PENDIENTE;
    }

    private static boolean esUno(Byte flag) {
        return flag != null && flag == 1;
    }

    private DebitoEstado toDebito(DebitoChequeraEstado debito, List<CuotaPagoEstado> cuotaPagos) {
        BigDecimal importe = cuotaPagos.stream()
                .filter(c -> Objects.equals(c.getProductoId(), debito.getProductoId())
                        && Objects.equals(c.getAlternativaId(), debito.getAlternativaId())
                        && Objects.equals(c.getCuotaId(), debito.getCuotaId()))
                .map(c -> c.getImporte1() != null ? c.getImporte1() : BigDecimal.ZERO)
                .findFirst()
                .orElse(BigDecimal.ZERO);

        LocalDate fechaVencimiento = debito.getFechaVencimiento() != null
                ? debito.getFechaVencimiento().withOffsetSameInstant(ZoneOffset.UTC).toLocalDate()
                : null;
        LocalDateTime fechaEnvio = debito.getFechaEnvio() != null
                ? debito.getFechaEnvio().withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime()
                : null;

        String tipoDebito = safeLookup(() -> gateway.findDebitoTipoNombre(debito.getDebitoTipoId()),
                "Tipo de débito {} no encontrado para el estado de chequera", debito.getDebitoTipoId());

        return new DebitoEstado(
                debito.getCuotaId(),
                importe,
                fechaVencimiento,
                debito.getCbu(),
                tipoDebito,
                fechaEnvio,
                debito.getRechazado() != null && debito.getRechazado() != 0,
                debito.getMotivoRechazo());
    }
}
