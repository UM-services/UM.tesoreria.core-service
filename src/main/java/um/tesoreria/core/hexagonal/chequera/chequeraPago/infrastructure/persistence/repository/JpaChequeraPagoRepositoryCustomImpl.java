package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoPlanilla;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.ports.in.GetAllTipoPagoUseCase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class JpaChequeraPagoRepositoryCustomImpl implements JpaChequeraPagoRepositoryCustom {

    private final EntityManager entityManager;
    private final ObjectProvider<GetAllTipoPagoUseCase> getAllTipoPagoUseCaseProvider;

    public JpaChequeraPagoRepositoryCustomImpl(EntityManager entityManager,
                                               ObjectProvider<GetAllTipoPagoUseCase> getAllTipoPagoUseCaseProvider) {
        this.entityManager = entityManager;
        this.getAllTipoPagoUseCaseProvider = getAllTipoPagoUseCaseProvider;
    }

    @Override
    public List<ChequeraPagoEntity> findWithGraphByFacultadIdAndTipoChequeraIdAndChequeraSerieIdIn(
            Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds) {
        if (chequeraSerieIds == null || chequeraSerieIds.isEmpty()) {
            return List.of();
        }
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<ChequeraPagoEntity> query = cb.createQuery(ChequeraPagoEntity.class);
        Root<ChequeraPagoEntity> pago = query.from(ChequeraPagoEntity.class);
        query.select(pago).distinct(true);
        query.where(
                cb.equal(pago.get("facultadId"), facultadId),
                cb.equal(pago.get("tipoChequeraId"), tipoChequeraId),
                pago.get("chequeraSerieId").in(chequeraSerieIds),
                cb.isNotNull(pago.get("chequeraCuotaId")));

        return entityManager.createQuery(query).getResultList();
    }

    @Override
    public List<ChequeraPagoPlanilla> findPlanilla(Integer facultadId, Integer tipoChequeraId,
                                                   List<Long> chequeraSerieIds) {
        if (chequeraSerieIds == null || chequeraSerieIds.isEmpty()) {
            return List.of();
        }
        Map<Integer, String> tiposPago = new HashMap<>();
        var tipoPagoUseCase = getAllTipoPagoUseCaseProvider.getIfAvailable();
        if (tipoPagoUseCase != null) {
            for (var tipo : tipoPagoUseCase.getAllTipoPago()) {
                if (tipo.getTipoPagoId() != null) {
                    tiposPago.put(tipo.getTipoPagoId(), tipo.getNombre());
                }
            }
        }
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ChequeraPagoEntity> pago = query.from(ChequeraPagoEntity.class);

        query.multiselect(
                pago.get("chequeraPagoId").alias("chequeraPagoId"),
                pago.get("facultadId").alias("facultadId"),
                cb.nullLiteral(String.class).alias("facultadNombre"),
                pago.get("tipoChequeraId").alias("tipoChequeraId"),
                cb.nullLiteral(String.class).alias("tipoChequeraNombre"),
                pago.get("chequeraSerieId").alias("chequeraSerieId"),
                cb.nullLiteral(Integer.class).alias("lectivoId"),
                cb.nullLiteral(String.class).alias("lectivoNombre"),
                cb.nullLiteral(Integer.class).alias("geograficaId"),
                cb.nullLiteral(String.class).alias("geograficaNombre"),
                cb.nullLiteral(java.math.BigDecimal.class).alias("personaId"),
                cb.nullLiteral(Integer.class).alias("documentoId"),
                cb.nullLiteral(String.class).alias("apellido"),
                cb.nullLiteral(String.class).alias("personaNombre"),
                pago.get("mes").alias("mes"),
                pago.get("anho").alias("anho"),
                pago.get("fecha").alias("fecha"),
                pago.get("importe").alias("importe"),
                pago.get("tipoPagoId").alias("tipoPagoId"),
                cb.nullLiteral(String.class).alias("emailInstitucional"),
                cb.nullLiteral(String.class).alias("emailPersonal"));

        query.where(
                cb.equal(pago.get("facultadId"), facultadId),
                cb.equal(pago.get("tipoChequeraId"), tipoChequeraId),
                pago.get("chequeraSerieId").in(chequeraSerieIds),
                cb.isNotNull(pago.get("chequeraCuotaId")));

        return entityManager.createQuery(query).getResultList().stream()
                .map(row -> toPlanilla(row, tiposPago))
                .toList();
    }

    private ChequeraPagoPlanilla toPlanilla(Tuple row, Map<Integer, String> tiposPago) {
        Integer tipoPagoId = row.get("tipoPagoId", Integer.class);
        return ChequeraPagoPlanilla.builder()
                .chequeraPagoId(row.get("chequeraPagoId", Long.class))
                .facultadId(row.get("facultadId", Integer.class))
                .facultadNombre(orEmpty(row.get("facultadNombre", String.class)))
                .tipoChequeraId(row.get("tipoChequeraId", Integer.class))
                .tipoChequeraNombre(orEmpty(row.get("tipoChequeraNombre", String.class)))
                .chequeraSerieId(row.get("chequeraSerieId", Long.class))
                .lectivoId(row.get("lectivoId", Integer.class))
                .lectivoNombre(orEmpty(row.get("lectivoNombre", String.class)))
                .geograficaId(row.get("geograficaId", Integer.class))
                .geograficaNombre(orEmpty(row.get("geograficaNombre", String.class)))
                .personaId(row.get("personaId", java.math.BigDecimal.class))
                .documentoId(row.get("documentoId", Integer.class))
                .apellido(orEmpty(row.get("apellido", String.class)))
                .nombre(orEmpty(row.get("personaNombre", String.class)))
                .mes(row.get("mes", Integer.class))
                .anho(row.get("anho", Integer.class))
                .fecha(row.get("fecha", java.time.OffsetDateTime.class))
                .importe(row.get("importe", java.math.BigDecimal.class))
                .tipoPagoNombre(orEmpty(tipoPagoId == null ? null : tiposPago.get(tipoPagoId)))
                .emailInstitucional(orEmpty(row.get("emailInstitucional", String.class)))
                .emailPersonal(orEmpty(row.get("emailPersonal", String.class)))
                .build();
    }

    private String orEmpty(String value) {
        return value == null ? "" : value;
    }

}
