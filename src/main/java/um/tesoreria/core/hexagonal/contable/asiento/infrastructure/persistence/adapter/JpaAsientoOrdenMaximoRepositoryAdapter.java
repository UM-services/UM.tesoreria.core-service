package um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.adapter;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetMaxOrdenContableProveedorMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.out.AsientoOrdenMaximoRepository;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.entity.AsientoEntity;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.GetMaxOrdenContableAsientoIngresoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindLastByFechaUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.FindAllEjercicioUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetMaxOrdenContableEntregaUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetMaxOrdenContableValorMovimientoUseCase;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Siembra de la secuencia con el máximo que ya existe en cualquiera de las fuentes donde el
 * legacy reserva un orden antes de escribir {@code movcon}: {@code asiento}, {@code movcon},
 * {@code ingreso_asiento}, {@code valores}, los punteros de {@code movprov} y {@code entrega}, y
 * los cierres del ejercicio.
 *
 * <p>Incluir los punteros de {@code movprov} y {@code entrega} es imprescindible: una factura o
 * una asignación puede quedar apuntando a un orden sin filas en {@code asiento}/{@code movcon};
 * si la secuencia no lo ve, la próxima reserva reutiliza ese número y pisa el documento.</p>
 *
 * <p>Consulta la tabla propia con Criteria y las fuentes de otros slices mediante sus puertos
 * públicos, sin imports de entidades ajenas.</p>
 */
@Component
@RequiredArgsConstructor
public class JpaAsientoOrdenMaximoRepositoryAdapter implements AsientoOrdenMaximoRepository {

    private final EntityManager entityManager;
    private final FindLastByFechaUseCase findLastByFechaUseCase;
    private final FindAllEjercicioUseCase findAllEjercicioUseCase;
    private final GetMaxOrdenContableAsientoIngresoUseCase getMaxOrdenContableAsientoIngresoUseCase;
    private final GetMaxOrdenContableValorMovimientoUseCase getMaxOrdenContableValorMovimientoUseCase;
    private final GetMaxOrdenContableProveedorMovimientoUseCase getMaxOrdenContableProveedorMovimientoUseCase;
    private final GetMaxOrdenContableEntregaUseCase getMaxOrdenContableEntregaUseCase;

    @Override
    public int maxOrden(OffsetDateTime fecha) {
        OffsetDateTime contable = fecha.withOffsetSameInstant(ZoneOffset.UTC);
        var ultimoMovcon = findLastByFechaUseCase.findLastByFecha(contable);
        int maxMovcon = ultimoMovcon.getOrdenContable() == null ? 0 : ultimoMovcon.getOrdenContable();
        return Math.max(
                Math.max(max(AsientoEntity.class, "fecha", "orden", contable), maxMovcon),
                Math.max(
                        Math.max(
                                Math.max(getMaxOrdenContableAsientoIngresoUseCase.maxOrdenContable(contable),
                                        getMaxOrdenContableValorMovimientoUseCase.maxOrdenContable(contable)),
                                Math.max(getMaxOrdenContableProveedorMovimientoUseCase.maxOrdenContable(contable),
                                        getMaxOrdenContableEntregaUseCase.maxOrdenContable(contable))),
                        maxCierres(contable)));
    }

    /** {@code MAX(orden)} de las filas de la entidad propia cuya fecha contable es la pedida. */
    private int max(Class<?> entidad, String campoFecha, String campoOrden, OffsetDateTime fecha) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Integer> query = builder.createQuery(Integer.class);
        Root<?> root = query.from(entidad);
        query.select(builder.max(root.get(campoOrden)));
        query.where(builder.equal(root.get(campoFecha), fecha));
        Integer valor = entityManager.createQuery(query).getSingleResult();
        return valor == null ? 0 : valor;
    }

    /**
     * {@code MAX(GREATEST(ordenContableResultado, ordenContableBienesUso))} de los ejercicios que
     * cierran en la fecha, calculado como el máximo de los dos máximos.
     */
    private int maxCierres(OffsetDateTime fecha) {
        int maximo = 0;
        for (var ejercicio : findAllEjercicioUseCase.findAll()) {
            if (ejercicio.getFechaFinal() != null && ejercicio.getFechaFinal().equals(fecha.toLocalDate())) {
                int resultado = ejercicio.getOrdenContableResultado() == null ? 0 : ejercicio.getOrdenContableResultado();
                int bienesUso = ejercicio.getOrdenContableBienesUso() == null ? 0 : ejercicio.getOrdenContableBienesUso();
                maximo = Math.max(maximo, Math.max(resultado, bienesUso));
            }
        }
        return maximo;
    }
}
