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
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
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
    private final GetValorMovimientosByIdInUseCase getValorMovimientosByIdInUseCase;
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
        var movimientos = searchProveedorMovimientosOrdenPagoUseCase.search(
                new SearchProveedorMovimientosOrdenPagoUseCase.Request(
                        inicioDelDia(ejercicio.get().getFechaInicio()),
                        inicioDelDia(ejercicio.get().getFechaFinal()),
                        inicioDelDia(filtro.desde()),
                        inicioDelDiaSiguiente(filtro.hasta()),
                        filtro.geograficaId(),
                        filtro.proveedorId()));
        if (movimientos.isEmpty()) {
            return List.of();
        }

        List<Long> movimientoIds = movimientos.stream()
                .map(m -> m.proveedorMovimientoId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, List<ValorFiltro>> valoresPorMovimiento = valoresPorMovimiento(movimientoIds);
        Map<Integer, String> razonesSociales = razonesSociales(movimientos.stream()
                .map(m -> m.proveedorId())
                .filter(Objects::nonNull)
                .distinct()
                .toList());

        return movimientos.stream()
                .filter(m -> cumpleFiltroValores(
                        m.nombreBeneficiario(),
                        m.concepto(),
                        filtro.texto(),
                        filtro.numeroValor(),
                        valoresPorMovimiento.getOrDefault(m.proveedorMovimientoId(), List.of())))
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

    private Map<Long, List<ValorFiltro>> valoresPorMovimiento(List<Long> movimientoIds) {
        if (movimientoIds.isEmpty()) {
            return Map.of();
        }
        var asociaciones = getProveedorValoresByProveedorMovimientoIdsUseCase
                .getProveedorValores(movimientoIds);
        if (asociaciones.isEmpty()) {
            return Map.of();
        }
        List<Long> valorIds = asociaciones.stream()
                .map(v -> v.valorMovimientoId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (valorIds.isEmpty()) {
            return Map.of();
        }
        var valores = getValorMovimientosByIdInUseCase.getValorMovimientos(valorIds);
        Map<Long, ValorFiltro> valoresPorId = new HashMap<>();
        for (var valor : valores) {
            valoresPorId.put(valor.valorMovimientoId(),
                    new ValorFiltro(valor.numero(), valor.nombreTitular()));
        }
        Map<Long, List<ValorFiltro>> porMovimiento = new HashMap<>();
        for (var asociacion : asociaciones) {
            var valor = valoresPorId.get(asociacion.valorMovimientoId());
            if (valor != null) {
                porMovimiento.computeIfAbsent(asociacion.proveedorMovimientoId(), k -> new ArrayList<>())
                        .add(valor);
            }
        }
        return porMovimiento;
    }

    private static boolean cumpleFiltroValores(String nombreBeneficiario,
                                               String concepto,
                                               String textoFiltro,
                                               Long numeroValor,
                                               List<ValorFiltro> valores) {
        if (valores.isEmpty()) {
            return false;
        }
        if (numeroValor != null && valores.stream().noneMatch(v -> numeroValor.equals(v.numero()))) {
            return false;
        }
        String texto = textoFiltro == null || textoFiltro.isBlank() ? null : textoFiltro.trim();
        if (texto == null) {
            return true;
        }
        boolean coincideCampoPropio = contiene(nombreBeneficiario, texto) || contiene(concepto, texto);
        if (coincideCampoPropio) {
            return true;
        }
        if (numeroValor != null) {
            return valores.stream()
                    .anyMatch(v -> numeroValor.equals(v.numero()) && contiene(v.nombreTitular(), texto));
        }
        return valores.stream().anyMatch(v -> contiene(v.nombreTitular(), texto));
    }

    private static boolean contiene(String valor, String texto) {
        if (valor == null || texto == null) {
            return false;
        }
        return valor.toLowerCase(Locale.ROOT).contains(texto.toLowerCase(Locale.ROOT));
    }

    private Map<Integer, String> razonesSociales(List<Integer> proveedorIds) {
        if (proveedorIds.isEmpty()) {
            return Map.of();
        }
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

    private record ValorFiltro(Long numero, String nombreTitular) {
    }
}
