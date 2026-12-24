package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.FindLectivosBySeriesUseCase;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.in.FindLectivosReemplazoBySeriesUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.ClaveImputacion;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.ClaveSerie;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.AsientoIngresoReferenciaRepository;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.ports.in.FindCuentasImputacionByFacultadesUseCase;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Lecturas de referencia de la regeneración, resueltas en bloque a través de los puertos públicos
 * de cada slice dueño de la tabla.
 */
@Component
@RequiredArgsConstructor
public class JpaAsientoIngresoReferenciaRepositoryAdapter implements AsientoIngresoReferenciaRepository {

    private final FindLectivosBySeriesUseCase findLectivosBySeries;
    private final FindLectivosReemplazoBySeriesUseCase findLectivosReemplazoBySeries;
    private final FindCuentasImputacionByFacultadesUseCase findCuentasImputacionByFacultades;

    @Override
    public Map<ClaveSerie, Integer> findLectivosBySeries(Collection<ClaveSerie> claves) {
        Set<ClaveSerie> clavesDistintas = distintasClaves(claves);
        if (clavesDistintas.isEmpty()) {
            return Map.of();
        }
        var lectivos = findLectivosBySeries.findLectivos(clavesDistintas.stream()
                .map(clave -> new FindLectivosBySeriesUseCase.Clave(clave.facultadId(),
                        clave.tipoChequeraId(), clave.chequeraSerieId()))
                .toList());
        Map<ClaveSerie, Integer> resultado = new HashMap<>();
        lectivos.forEach((clave, lectivo) -> resultado.putIfAbsent(
                new ClaveSerie(clave.facultadId(), clave.tipoChequeraId(), clave.chequeraSerieId()),
                lectivo == null ? 0 : lectivo));
        return resultado;
    }

    @Override
    public Map<ClaveSerie, Integer> findLectivosReemplazoBySeries(Collection<ClaveSerie> claves) {
        Set<ClaveSerie> clavesDistintas = distintasClaves(claves);
        if (clavesDistintas.isEmpty()) {
            return Map.of();
        }
        var lectivos = findLectivosReemplazoBySeries.findLectivos(clavesDistintas.stream()
                .map(clave -> new FindLectivosReemplazoBySeriesUseCase.Clave(clave.facultadId(),
                        clave.tipoChequeraId(), clave.chequeraSerieId()))
                .toList());
        Map<ClaveSerie, Integer> resultado = new HashMap<>();
        lectivos.forEach((clave, lectivo) -> resultado.putIfAbsent(
                new ClaveSerie(clave.facultadId(), clave.tipoChequeraId(), clave.chequeraSerieId()),
                lectivo == null ? 0 : lectivo));
        return resultado;
    }

    @Override
    public Map<ClaveImputacion, BigDecimal> findCuentasByFacultades(Collection<Integer> facultades) {
        Set<Integer> ids = distintas(facultades);
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<ClaveImputacion, BigDecimal> cuentas = new HashMap<>();
        for (var fila : findCuentasImputacionByFacultades.findByFacultades(ids)) {
            if (fila.numeroCuenta() == null) {
                continue;
            }
            cuentas.putIfAbsent(new ClaveImputacion(fila.facultadId(), fila.lectivoId(),
                    fila.tipoChequeraId(), fila.productoId()), fila.numeroCuenta());
        }
        return cuentas;
    }

    private static Set<ClaveSerie> distintasClaves(Collection<ClaveSerie> claves) {
        Set<ClaveSerie> clavesDistintas = new LinkedHashSet<>();
        if (claves != null) {
            claves.stream().filter(Objects::nonNull).forEach(clavesDistintas::add);
        }
        return clavesDistintas;
    }

    private static <T> Set<T> distintas(Collection<T> valores) {
        Set<T> distintos = new LinkedHashSet<>();
        if (valores == null) {
            return distintos;
        }
        for (T valor : valores) {
            if (valor != null) {
                distintos.add(valor);
            }
        }
        return distintos;
    }

}
