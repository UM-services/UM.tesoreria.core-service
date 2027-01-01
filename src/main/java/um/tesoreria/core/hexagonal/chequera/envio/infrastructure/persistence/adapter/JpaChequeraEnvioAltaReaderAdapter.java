package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.adapter;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.ChequeraEnvioAlta;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.ChequeraEnvioAltaReader;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.ChequeraEnvioAltaEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Padrón de envío masivo: lee la vista {@code vw_chequera_alta} y resuelve las referencias
 * (persona, tipo de chequera, domicilio y tipo de arancel) por los puertos públicos de sus slices.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class JpaChequeraEnvioAltaReaderAdapter implements ChequeraEnvioAltaReader {

    private final EntityManager entityManager;
    private final ChequeraEnvioAltaEnricher enricher;

    @Override
    public List<ChequeraEnvioAlta> findAllByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId,
                                                                                 Integer facultadId,
                                                                                 Integer geograficaId) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = builder.createTupleQuery();
        Root<ChequeraEnvioAltaEntity> alta = query.from(ChequeraEnvioAltaEntity.class);
        query.multiselect(
                        alta.get("chequeraId").alias("chequeraId"),
                        alta.get("facultadId").alias("facultadId"),
                        alta.get("tipoChequeraId").alias("tipoChequeraId"),
                        alta.get("chequeraSerieId").alias("chequeraSerieId"),
                        alta.get("alternativaId").alias("alternativaId"),
                        alta.get("personaId").alias("personaId"),
                        alta.get("documentoId").alias("documentoId"),
                        alta.get("lectivoId").alias("lectivoId"),
                        alta.get("geograficaId").alias("geograficaId"),
                        alta.get("arancelTipoId").alias("arancelTipoId"),
                        alta.get("enviado").alias("enviado"))
                .where(builder.and(
                        builder.equal(alta.get("lectivoId"), lectivoId),
                        builder.equal(alta.get("facultadId"), facultadId),
                        builder.equal(alta.get("geograficaId"), geograficaId)));

        List<ChequeraEnvioAltaEntity> entities = new ArrayList<>();
        for (Tuple fila : entityManager.createQuery(query).getResultList()) {
            entities.add(entity(fila));
        }
        List<ChequeraEnvioAlta> altas = new ArrayList<>(enricher.enrich(entities));
        altas.sort(ChequeraEnvioAltaEnricher.ORDEN);
        log.debug("Envío masivo: {} series para lectivo {} facultad {} sede {}",
                altas.size(), lectivoId, facultadId, geograficaId);
        return altas;
    }

    @Override
    public Optional<ChequeraEnvioAlta> findByChequeraId(Long chequeraId) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = builder.createTupleQuery();
        Root<ChequeraEnvioAltaEntity> alta = query.from(ChequeraEnvioAltaEntity.class);
        query.multiselect(
                        alta.get("chequeraId").alias("chequeraId"),
                        alta.get("facultadId").alias("facultadId"),
                        alta.get("tipoChequeraId").alias("tipoChequeraId"),
                        alta.get("chequeraSerieId").alias("chequeraSerieId"),
                        alta.get("alternativaId").alias("alternativaId"),
                        alta.get("personaId").alias("personaId"),
                        alta.get("documentoId").alias("documentoId"),
                        alta.get("lectivoId").alias("lectivoId"),
                        alta.get("geograficaId").alias("geograficaId"),
                        alta.get("arancelTipoId").alias("arancelTipoId"),
                        alta.get("enviado").alias("enviado"))
                .where(builder.equal(alta.get("chequeraId"), chequeraId));

        return entityManager.createQuery(query).getResultList().stream()
                .findFirst()
                .flatMap(fila -> enricher.enrich(List.of(entity(fila))).stream().findFirst());
    }

    private ChequeraEnvioAltaEntity entity(Tuple fila) {
        return ChequeraEnvioAltaEntity.builder()
                .chequeraId(fila.get("chequeraId", Long.class))
                .facultadId(fila.get("facultadId", Integer.class))
                .tipoChequeraId(fila.get("tipoChequeraId", Integer.class))
                .chequeraSerieId(fila.get("chequeraSerieId", Long.class))
                .alternativaId(fila.get("alternativaId", Integer.class))
                .personaId(fila.get("personaId", java.math.BigDecimal.class))
                .documentoId(fila.get("documentoId", Integer.class))
                .lectivoId(fila.get("lectivoId", Integer.class))
                .geograficaId(fila.get("geograficaId", Integer.class))
                .arancelTipoId(fila.get("arancelTipoId", Integer.class))
                .enviado(fila.get("enviado", Byte.class))
                .build();
    }

}
