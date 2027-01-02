package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetNombresByProveedorIdsUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoOrdenPagoByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.SearchProveedorMovimientosOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.UpdateProveedorMovimientoOrdenPagoDatosUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDatos;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoConsultaRepository;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdsUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.SearchValorMovimientoIdsUseCase;

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class OrdenPagoConsultaGatewayAdapter implements OrdenPagoConsultaRepository {

    private final GetEjercicioByIdUseCase getEjercicioByIdUseCase;
    private final SearchProveedorMovimientosOrdenPagoUseCase searchProveedorMovimientosOrdenPagoUseCase;
    private final GetProveedorMovimientoOrdenPagoByIdUseCase getProveedorMovimientoOrdenPagoByIdUseCase;
    private final UpdateProveedorMovimientoOrdenPagoDatosUseCase updateProveedorMovimientoOrdenPagoDatosUseCase;
    private final GetProveedorValoresByProveedorMovimientoIdsUseCase getProveedorValoresByProveedorMovimientoIdsUseCase;
    private final SearchValorMovimientoIdsUseCase searchValorMovimientoIdsUseCase;
    private final GetNombresByProveedorIdsUseCase getNombresByProveedorIdsUseCase;

    @Override
    public List<OrdenPagoResumen> search(OrdenPagoFiltro filtro) {
        if (filtro == null || filtro.ejercicioId() == null) {
            return List.of();
        }
        var ejercicio = getEjercicioByIdUseCase.getEjercicioById(filtro.ejercicioId());
        if (ejercicio.isEmpty()
                || ejercicio.get().getFechaInicio() == null
                || ejercicio.get().getFechaFinal() == null) {
            return List.of();
        }
        String texto = filtro.texto() == null || filtro.texto().isBlank() ? null : filtro.texto().trim();
        if (texto != null && !esLatin1(texto)) {
            return List.of();
        }
        List<Long> ordenIds = searchProveedorMovimientosOrdenPagoUseCase.searchIds(
                new SearchProveedorMovimientosOrdenPagoUseCase.Request(
                        inicioDelDia(ejercicio.get().getFechaInicio()),
                        inicioDelDia(ejercicio.get().getFechaFinal()),
                        inicioDelDia(filtro.desde()),
                        inicioDelDiaSiguiente(filtro.hasta()),
                        filtro.geograficaId(),
                        filtro.proveedorId()));
        Map<Long, List<Long>> ordenesPorValor = ordenesPorValor(ordenIds);
        List<Long> valorIds = buscarValores(ordenesPorValor.keySet(), filtro.numeroValor(), null);
        List<Long> valorIdsPorTitular = texto == null ? List.of() : buscarValores(valorIds, null, texto);

        var movimientos = searchProveedorMovimientosOrdenPagoUseCase.search(
                new SearchProveedorMovimientosOrdenPagoUseCase.Filtro(
                        ordenesDe(valorIds, ordenesPorValor),
                        texto,
                        ordenesDe(valorIdsPorTitular, ordenesPorValor)));
        Map<Integer, String> razonesSociales = razonesSociales(movimientos.stream()
                .map(m -> m.proveedorId())
                .filter(Objects::nonNull)
                .distinct()
                .toList());

        return movimientos.stream()
                .map(m -> resumen(
                        m.proveedorMovimientoId(),
                        m.prefijo(),
                        m.numeroComprobante(),
                        m.proveedorId(),
                        razonesSociales.get(m.proveedorId()),
                        m.nombreBeneficiario(),
                        m.concepto(),
                        m.fechaComprobante(),
                        m.importe(),
                        m.fechaAnulacion(),
                        m.geograficaId()))
                .toList();
    }

    @Override
    public java.util.Optional<OrdenPagoResumen> findOrdenPago(Long proveedorMovimientoId) {
        return getProveedorMovimientoOrdenPagoByIdUseCase
                .getProveedorMovimientoOrdenPagoById(proveedorMovimientoId)
                .map(m -> resumen(
                        m.proveedorMovimientoId(),
                        m.prefijo(),
                        m.numeroComprobante(),
                        m.proveedorId(),
                        razonSocial(m.proveedorId()),
                        m.nombreBeneficiario(),
                        m.concepto(),
                        m.fechaComprobante(),
                        m.importe(),
                        m.fechaAnulacion(),
                        m.geograficaId()));
    }

    @Override
    public OrdenPagoResumen updateDatos(Long proveedorMovimientoId, OrdenPagoDatos datos) {
        var actualizado = updateProveedorMovimientoOrdenPagoDatosUseCase
                .updateDatos(proveedorMovimientoId, datos.nombreBeneficiario(), datos.concepto())
                .orElseThrow(() -> new OrdenPagoException(proveedorMovimientoId));
        return resumen(
                actualizado.proveedorMovimientoId(),
                actualizado.prefijo(),
                actualizado.numeroComprobante(),
                actualizado.proveedorId(),
                razonSocial(actualizado.proveedorId()),
                actualizado.nombreBeneficiario(),
                actualizado.concepto(),
                actualizado.fechaComprobante(),
                actualizado.importe(),
                actualizado.fechaAnulacion(),
                actualizado.geograficaId());
    }

    private Map<Long, List<Long>> ordenesPorValor(List<Long> ordenIds) {
        Map<Long, List<Long>> ordenesPorValor = new HashMap<>();
        for (var referencia : getProveedorValoresByProveedorMovimientoIdsUseCase.getProveedorValores(ordenIds)) {
            if (referencia.valorMovimientoId() != null) {
                ordenesPorValor.computeIfAbsent(referencia.valorMovimientoId(), k -> new ArrayList<>())
                        .add(referencia.proveedorMovimientoId());
            }
        }
        return ordenesPorValor;
    }

    private List<Long> buscarValores(Collection<Long> valorIds, Long numero, String titular) {
        return searchValorMovimientoIdsUseCase.searchIds(
                new SearchValorMovimientoIdsUseCase.Request(List.copyOf(valorIds), numero, titular));
    }

    private static List<Long> ordenesDe(List<Long> valorIds, Map<Long, List<Long>> ordenesPorValor) {
        return valorIds.stream()
                .flatMap(valorId -> ordenesPorValor.get(valorId).stream())
                .distinct()
                .toList();
    }

    /**
     * Las columnas son {@code varchar} latin1 (cp1252 en MySQL): un carácter que no representan no
     * puede coincidir, y compararlo con {@code LIKE} da error de collation.
     */
    private static boolean esLatin1(String texto) {
        return Charset.forName("windows-1252").newEncoder().canEncode(texto);
    }

    private Map<Integer, String> razonesSociales(List<Integer> proveedorIds) {
        Map<Integer, String> razones = new HashMap<>();
        for (var proveedor : getNombresByProveedorIdsUseCase.getNombresByProveedorIds(proveedorIds)) {
            razones.put(proveedor.proveedorId(), proveedor.razonSocial());
        }
        return razones;
    }

    private String razonSocial(Integer proveedorId) {
        if (proveedorId == null) {
            return null;
        }
        return getNombresByProveedorIdsUseCase.getNombresByProveedorIds(List.of(proveedorId)).stream()
                .findFirst()
                .map(p -> p.razonSocial())
                .orElse(null);
    }

    private static OrdenPagoResumen resumen(Long proveedorMovimientoId,
                                            Integer prefijo,
                                            Long numeroComprobante,
                                            Integer proveedorId,
                                            String proveedor,
                                            String nombreBeneficiario,
                                            String concepto,
                                            OffsetDateTime fechaComprobante,
                                            BigDecimal importe,
                                            OffsetDateTime fechaAnulacion,
                                            Integer geograficaId) {
        return new OrdenPagoResumen(
                proveedorMovimientoId,
                prefijo,
                numeroComprobante,
                proveedorId,
                proveedor,
                nombreBeneficiario,
                concepto,
                fechaComprobante,
                importe,
                fechaAnulacion,
                geograficaId);
    }

    private static OffsetDateTime inicioDelDia(LocalDate fecha) {
        return fecha == null ? null : fecha.atStartOfDay().atOffset(ZoneOffset.UTC);
    }

    private static OffsetDateTime inicioDelDiaSiguiente(LocalDate fecha) {
        if (fecha == null || fecha.getYear() > 9998) {
            return null;
        }
        return fecha.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC);
    }
}
