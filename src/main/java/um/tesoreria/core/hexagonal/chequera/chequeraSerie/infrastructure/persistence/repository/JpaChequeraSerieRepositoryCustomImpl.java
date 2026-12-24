package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieClave;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieEstadoUsuario;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.FacultadSedeChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JpaChequeraSerieRepositoryCustomImpl implements JpaChequeraSerieRepositoryCustom {

    private final EntityManager entityManager;

    public JpaChequeraSerieRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<String> findPersonaKeysByFacultadIdIn(List<Integer> facultadIds) {
        if (facultadIds == null || facultadIds.isEmpty()) {
            return List.of();
        }
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ChequeraSerieEntity> root = query.from(ChequeraSerieEntity.class);
        query.multiselect(
                        root.<BigDecimal>get("personaId").alias("personaId"),
                        root.<Integer>get("documentoId").alias("documentoId"))
                .distinct(true)
                .where(root.<Integer>get("facultadId").in(facultadIds));
        return entityManager.createQuery(query).getResultList().stream()
                .map(row -> {
                    BigDecimal personaId = row.get("personaId", BigDecimal.class);
                    Integer documentoId = row.get("documentoId", Integer.class);
                    if (personaId == null || documentoId == null) {
                        return null;
                    }
                    return personaId.toPlainString() + "." + documentoId;
                })
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
    }

    @Override
    public List<FacultadSedeChequera> findAllFacultadSedeByLectivo(Integer lectivoId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ChequeraSerieEntity> serie = query.from(ChequeraSerieEntity.class);

        var facultadId = serie.<Integer>get("facultadId");
        var geograficaId = serie.<Integer>get("geograficaId");
        query.multiselect(
                facultadId.alias("facultadId"),
                geograficaId.alias("geograficaId"),
                cb.count(serie).alias("cantidad"));
        query.where(cb.equal(serie.get("lectivoId"), lectivoId));
        query.groupBy(facultadId, geograficaId);
        query.orderBy(cb.asc(facultadId), cb.asc(geograficaId));

        return entityManager.createQuery(query).getResultList().stream()
                .map(row -> new FacultadSedeChequera(
                        row.get("facultadId", Integer.class),
                        null,
                        row.get("geograficaId", Integer.class),
                        null,
                        row.get("cantidad", Long.class)))
                .toList();
    }

    @Override
    public List<ChequeraSerieClave> findClavesByLectivoId(Integer lectivoId) {
        return findClaves((cb, root) -> new Predicate[]{cb.equal(root.get("lectivoId"), lectivoId)});
    }

    @Override
    public List<ChequeraSerieClave> findClavesByGeograficaId(Integer geograficaId) {
        return findClaves((cb, root) -> new Predicate[]{cb.equal(root.get("geograficaId"), geograficaId)});
    }

    @Override
    public List<ChequeraSerieClave> findClavesByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId) {
        return findClaves((cb, root) -> new Predicate[]{
                cb.equal(root.get("facultadId"), facultadId),
                cb.equal(root.get("lectivoId"), lectivoId)
        });
    }

    @Override
    public List<ChequeraSerieClave> findClavesByFacultadIdAndLectivoIdAndGeograficaId(Integer facultadId,
                                                                                     Integer lectivoId,
                                                                                     Integer geograficaId) {
        return findClaves((cb, root) -> new Predicate[]{
                cb.equal(root.get("facultadId"), facultadId),
                cb.equal(root.get("lectivoId"), lectivoId),
                cb.equal(root.get("geograficaId"), geograficaId)
        });
    }

    @Override
    public List<ChequeraSerieClave> findClavesByFacultadIdAndTipoChequeraIdAndLectivoIdAndGeograficaId(
            Integer facultadId, Integer tipoChequeraId, Integer lectivoId, Integer geograficaId) {
        return findClaves((cb, root) -> new Predicate[]{
                cb.equal(root.get("facultadId"), facultadId),
                cb.equal(root.get("tipoChequeraId"), tipoChequeraId),
                cb.equal(root.get("lectivoId"), lectivoId),
                cb.equal(root.get("geograficaId"), geograficaId)
        });
    }

    private List<ChequeraSerieClave> findClaves(WhereBuilder whereBuilder) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ChequeraSerieEntity> root = query.from(ChequeraSerieEntity.class);
        query.multiselect(
                root.get("chequeraId").alias("chequeraId"),
                root.get("facultadId").alias("facultadId"),
                root.get("tipoChequeraId").alias("tipoChequeraId"),
                root.get("chequeraSerieId").alias("chequeraSerieId"));
        query.where(whereBuilder.build(cb, root));
        query.distinct(true);
        return entityManager.createQuery(query).getResultList().stream()
                .map(row -> new ChequeraSerieClave(
                        row.get("chequeraId", Long.class),
                        row.get("facultadId", Integer.class),
                        row.get("tipoChequeraId", Integer.class),
                        row.get("chequeraSerieId", Long.class)))
                .toList();
    }

    @Override
    public Page<ChequeraSerieEstadoUsuario> findEstadoUsuarioByLectivoIdAndFacultadIdIn(
            Integer lectivoId, List<Integer> facultadIds, Pageable pageable) {
        return findEstadoUsuario(facultadIds, PageableCursor.of(pageable),
                (cb, root) -> new Predicate[]{
                        cb.equal(root.get("lectivoId"), lectivoId),
                        root.get("facultadId").in(facultadIds)
                });
    }

    @Override
    public Page<ChequeraSerieEstadoUsuario> findEstadoUsuarioByLectivoIdAndFacultadIdInAndPersonaIdAndDocumentoId(
            Integer lectivoId, List<Integer> facultadIds, BigDecimal personaId, Integer documentoId, Pageable pageable) {
        return findEstadoUsuario(facultadIds, PageableCursor.of(pageable),
                (cb, root) -> new Predicate[]{
                        cb.equal(root.get("lectivoId"), lectivoId),
                        root.get("facultadId").in(facultadIds),
                        cb.equal(root.get("personaId"), personaId),
                        cb.equal(root.get("documentoId"), documentoId)
                });
    }

    @Override
    public Page<ChequeraSerieEstadoUsuario> findEstadoUsuarioByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn(
            Integer lectivoId, List<Integer> facultadIds, List<Integer> geograficaIds,
            List<Integer> tipoChequeraIds, Pageable pageable) {
        return findEstadoUsuario(facultadIds, PageableCursor.of(pageable),
                (cb, root) -> new Predicate[]{
                        cb.equal(root.get("lectivoId"), lectivoId),
                        root.get("facultadId").in(facultadIds),
                        root.get("geograficaId").in(geograficaIds),
                        root.get("tipoChequeraId").in(tipoChequeraIds)
                });
    }

    @Override
    public Page<ChequeraSerieEstadoUsuario> findEstadoUsuarioByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdInAndPersonaIdAndDocumentoId(
            Integer lectivoId, List<Integer> facultadIds, List<Integer> geograficaIds,
            List<Integer> tipoChequeraIds, BigDecimal personaId, Integer documentoId, Pageable pageable) {
        return findEstadoUsuario(facultadIds, PageableCursor.of(pageable),
                (cb, root) -> new Predicate[]{
                        cb.equal(root.get("lectivoId"), lectivoId),
                        root.get("facultadId").in(facultadIds),
                        root.get("geograficaId").in(geograficaIds),
                        root.get("tipoChequeraId").in(tipoChequeraIds),
                        cb.equal(root.get("personaId"), personaId),
                        cb.equal(root.get("documentoId"), documentoId)
                });
    }

    private Page<ChequeraSerieEstadoUsuario> findEstadoUsuario(List<Integer> facultadIds, PageableCursor cursor,
                                                                WhereBuilder whereBuilder) {
        if (facultadIds == null || facultadIds.isEmpty()) {
            return Page.empty(cursor.pageable);
        }
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ChequeraSerieEntity> root = query.from(ChequeraSerieEntity.class);

        query.multiselect(
                root.get("chequeraId").alias("chequeraId"),
                root.get("facultadId").alias("facultadId"),
                root.get("tipoChequeraId").alias("tipoChequeraId"),
                root.get("chequeraSerieId").alias("chequeraSerieId"),
                root.get("personaId").alias("personaId"),
                root.get("documentoId").alias("documentoId"),
                root.get("lectivoId").alias("lectivoId"),
                root.get("geograficaId").alias("geograficaId"),
                root.get("alternativaId").alias("alternativaId"),
                root.get("becaPorcentaje").alias("becaPorcentaje"),
                root.get("hpum").alias("hpum"),
                root.get("asentado").alias("asentado"),
                root.get("enviado").alias("enviado"),
                root.get("retenida").alias("retenida"));

        Predicate[] predicates = whereBuilder.build(cb, root);
        query.where(predicates);
        applySort(cb, query, root, cursor.pageable.getSort());

        var typedQuery = entityManager.createQuery(query);
        if (cursor.pageable.isPaged()) {
            typedQuery.setFirstResult((int) cursor.pageable.getOffset());
            typedQuery.setMaxResults(cursor.pageable.getPageSize());
        }
        List<ChequeraSerieEstadoUsuario> content = typedQuery.getResultList().stream()
                .map(this::toEstadoUsuario)
                .toList();

        if (!cursor.pageable.isPaged()) {
            return new PageImpl<>(content, cursor.pageable, content.size());
        }

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<ChequeraSerieEntity> countRoot = countQuery.from(ChequeraSerieEntity.class);
        countQuery.select(cb.count(countRoot));
        countQuery.where(whereBuilder.build(cb, countRoot));
        long total = entityManager.createQuery(countQuery).getSingleResult();
        return new PageImpl<>(content, cursor.pageable, total);
    }

    private void applySort(CriteriaBuilder cb, CriteriaQuery<Tuple> query, Root<ChequeraSerieEntity> root, Sort sort) {
        if (sort == null || sort.isUnsorted()) {
            return;
        }
        List<Order> orders = new ArrayList<>();
        for (Sort.Order order : sort) {
            orders.add(order.isAscending() ? cb.asc(root.get(order.getProperty())) : cb.desc(root.get(order.getProperty())));
        }
        query.orderBy(orders);
    }

    private ChequeraSerieEstadoUsuario toEstadoUsuario(Tuple row) {
        return ChequeraSerieEstadoUsuario.builder()
                .chequeraId(row.get("chequeraId", Long.class))
                .facultadId(row.get("facultadId", Integer.class))
                .tipoChequeraId(row.get("tipoChequeraId", Integer.class))
                .chequeraSerieId(row.get("chequeraSerieId", Long.class))
                .personaId(row.get("personaId", BigDecimal.class))
                .documentoId(row.get("documentoId", Integer.class))
                .lectivoId(row.get("lectivoId", Integer.class))
                .geograficaId(row.get("geograficaId", Integer.class))
                .alternativaId(row.get("alternativaId", Integer.class))
                .becaPorcentaje(row.get("becaPorcentaje", BigDecimal.class))
                .hpum(row.get("hpum", Byte.class))
                .asentado(row.get("asentado", Byte.class))
                .enviado(row.get("enviado", Byte.class))
                .retenida(row.get("retenida", Byte.class))
                .build();
    }

    @FunctionalInterface
    private interface WhereBuilder {
        Predicate[] build(CriteriaBuilder cb, Root<ChequeraSerieEntity> root);
    }

    private record PageableCursor(Pageable pageable) {
        static PageableCursor of(Pageable pageable) {
            return new PageableCursor(pageable == null ? Pageable.unpaged() : pageable);
        }
    }

}
