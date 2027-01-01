package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaEscalarUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.persistence.entity.MercadoPagoContextEntity;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class JpaMercadoPagoContextRepositoryCustomImpl implements JpaMercadoPagoContextRepositoryCustom {

    private static final byte ACTIVO = 1;
    private static final byte NO_ACTIVO = 0;
    private static final int DIAS_REINTENTO = 30;

    private final EntityManager entityManager;
    private final ObjectProvider<GetChequeraCuotaEscalarUseCase> getChequeraCuotaEscalarUseCaseProvider;

    @Override
    public List<MercadoPagoContextEntity> findRenovaciones(OffsetDateTime desde,
                                                           OffsetDateTime hastaExclusivo,
                                                           boolean reintentos,
                                                           OffsetDateTime afterFecha,
                                                           Long afterId,
                                                           int size) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<MercadoPagoContextEntity> cq = cb.createQuery(MercadoPagoContextEntity.class);
        Root<MercadoPagoContextEntity> contexto = cq.from(MercadoPagoContextEntity.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(contexto.get("activo"), ACTIVO));
        predicates.add(cb.isNotNull(contexto.get("chequeraCuotaId")));

        // Dos pasadas separadas para que MySQL pueda recorrer el indice (activo, fecha_vencimiento):
        //  - ventana:   vencimiento publicado dentro de [desde, hasta)
        //  - reintento: marcado changed=1 en la banda anterior a la ventana
        if (reintentos) {
            predicates.add(cb.equal(contexto.get("changed"), (byte) 1));
            predicates.add(cb.greaterThanOrEqualTo(contexto.get("fechaVencimiento"), desde.minusDays(DIAS_REINTENTO)));
            predicates.add(cb.lessThan(contexto.get("fechaVencimiento"), desde));
        } else {
            predicates.add(cb.greaterThanOrEqualTo(contexto.get("fechaVencimiento"), desde));
            predicates.add(cb.lessThan(contexto.get("fechaVencimiento"), hastaExclusivo));
        }

        // Keyset sobre (fechaVencimiento, id): es el orden del indice, evita el filesort y
        // permite recorrer el rango sin escanear la tabla completa.
        if (afterFecha != null) {
            long cursor = afterId == null ? 0L : afterId;
            predicates.add(cb.or(
                    cb.greaterThan(contexto.get("fechaVencimiento"), afterFecha),
                    cb.and(cb.equal(contexto.get("fechaVencimiento"), afterFecha),
                            cb.greaterThan(contexto.get("mercadoPagoContextId"), cursor))));
        }

        // Una sola fila por cuota: el contexto activo mas reciente. Si hubiera duplicados,
        // el barrido no trabaja dos veces la misma cuota (la sanitizacion se hace al tocar la cuota).
        Subquery<Long> ultimoActivo = cq.subquery(Long.class);
        Root<MercadoPagoContextEntity> sub = ultimoActivo.from(MercadoPagoContextEntity.class);
        ultimoActivo.select(cb.max(sub.get("mercadoPagoContextId")))
                .where(cb.equal(sub.get("chequeraCuotaId"), contexto.get("chequeraCuotaId")),
                        cb.equal(sub.get("activo"), ACTIVO));
        predicates.add(cb.equal(contexto.get("mercadoPagoContextId"), ultimoActivo));

        cq.select(contexto)
                .where(cb.and(predicates.toArray(Predicate[]::new)))
                .orderBy(cb.asc(contexto.get("fechaVencimiento")),
                        cb.asc(contexto.get("mercadoPagoContextId")));

        List<MercadoPagoContextEntity> contextos = entityManager.createQuery(cq).getResultList();
        if (contextos.isEmpty()) {
            return List.of();
        }
        List<Long> cuotaIds = contextos.stream()
                .map(MercadoPagoContextEntity::getChequeraCuotaId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        var cuotas = getChequeraCuotaEscalarUseCaseProvider.getObject().getByIds(cuotaIds);
        var cuotasPorId = cuotas.stream()
                .collect(Collectors.toMap(c -> c.getChequeraCuotaId(), c -> c, (a, b) -> a));

        List<MercadoPagoContextEntity> resultado = new ArrayList<>();
        for (MercadoPagoContextEntity contextoEntity : contextos) {
            if (resultado.size() >= size) {
                break;
            }
            var cuota = cuotasPorId.get(contextoEntity.getChequeraCuotaId());
            if (cuota == null) {
                continue;
            }
            // Solo cuotas que siguen pendientes.
            if (!esCero(cuota.getPagado()) || !esCero(cuota.getBaja()) || !esCero(cuota.getCompensada())) {
                continue;
            }
            // Debe existir un vencimiento posterior al publicado que ademas siga vigente:
            // nunca se publica un enlace con vencimiento en el pasado.
            boolean porVencimiento2 = mayorQue(cuota.getVencimiento2(), contextoEntity.getFechaVencimiento())
                    && mayorIgualQue(cuota.getVencimiento2(), hastaExclusivo);
            boolean porVencimiento3 = mayorQue(cuota.getVencimiento3(), contextoEntity.getFechaVencimiento())
                    && mayorIgualQue(cuota.getVencimiento3(), hastaExclusivo);
            if (!porVencimiento2 && !porVencimiento3) {
                continue;
            }
            resultado.add(contextoEntity);
        }
        return resultado;
    }

    @Override
    public List<Long> findChequeraCuotaIdsWithMultipleActiveContexts() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<MercadoPagoContextEntity> contexto = cq.from(MercadoPagoContextEntity.class);

        cq.select(contexto.get("chequeraCuotaId"))
                .where(cb.equal(contexto.get("activo"), ACTIVO),
                        cb.isNotNull(contexto.get("chequeraCuotaId")))
                .groupBy(contexto.get("chequeraCuotaId"))
                .having(cb.greaterThan(cb.count(contexto), 1L));

        return entityManager.createQuery(cq).getResultList();
    }

    @Override
    public List<MercadoPagoContextEntity> findPendientesCambio(Long afterId, int size) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<MercadoPagoContextEntity> cq = cb.createQuery(MercadoPagoContextEntity.class);
        Root<MercadoPagoContextEntity> contexto = cq.from(MercadoPagoContextEntity.class);

        List<Predicate> predicates = pendientesCambio(cb, contexto);
        if (afterId != null) {
            predicates.add(cb.greaterThan(contexto.get("mercadoPagoContextId"), afterId));
        }

        cq.select(contexto)
                .where(cb.and(predicates.toArray(Predicate[]::new)))
                .orderBy(cb.asc(contexto.get("mercadoPagoContextId")));

        List<MercadoPagoContextEntity> contextos = entityManager.createQuery(cq).getResultList();
        if (contextos.isEmpty()) {
            return List.of();
        }
        List<Long> cuotaIds = contextos.stream()
                .map(MercadoPagoContextEntity::getChequeraCuotaId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        var cuotas = getChequeraCuotaEscalarUseCaseProvider.getObject().getByIds(cuotaIds);
        var cuotasPorId = cuotas.stream()
                .collect(Collectors.toMap(c -> c.getChequeraCuotaId(), c -> c, (a, b) -> a));

        List<MercadoPagoContextEntity> resultado = new ArrayList<>();
        for (MercadoPagoContextEntity contextoEntity : contextos) {
            if (resultado.size() >= size) {
                break;
            }
            var cuota = cuotasPorId.get(contextoEntity.getChequeraCuotaId());
            if (cuota == null) {
                continue;
            }
            if (!esCero(cuota.getPagado()) || !esCero(cuota.getBaja()) || !esCero(cuota.getCompensada())) {
                continue;
            }
            resultado.add(contextoEntity);
        }
        return resultado;
    }

    @Override
    public long countPendientesCambio() {
        return findPendientesCambio(null, Integer.MAX_VALUE).size();
    }

    private List<Predicate> pendientesCambio(CriteriaBuilder cb, Root<MercadoPagoContextEntity> contexto) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(contexto.get("activo"), ACTIVO));
        predicates.add(cb.equal(contexto.get("changed"), (byte) 1));
        predicates.add(cb.isNotNull(contexto.get("chequeraCuotaId")));
        return predicates;
    }

    private static boolean esCero(Byte flag) {
        return Byte.valueOf(NO_ACTIVO).equals(flag);
    }

    private static boolean mayorQue(OffsetDateTime a, OffsetDateTime b) {
        return a != null && b != null && a.isAfter(b);
    }

    private static boolean mayorIgualQue(OffsetDateTime a, OffsetDateTime b) {
        return a != null && b != null && !a.isBefore(b);
    }

}
