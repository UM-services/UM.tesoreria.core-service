package um.tesoreria.core.hexagonal.personas.persona.infrastructure.persistence.adapter;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.personas.documento.domain.ports.in.GetAllDocumentosUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaSugerencia;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaChequeraGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaSugerenciaRepository;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Sugerencias de persona para un usuario: personas que tienen al menos una chequera serie en alguna
 * de las facultades asignadas al usuario ({@code EXISTS chequera_serie ⋈ usuario_chequera_facultad})
 * y cuyo apellido o nombre contiene todos los términos.
 *
 * <p>Se resuelve con Criteria y proyección de tupla (no se hidratan entidades ni asociaciones). El
 * orden replica el del legacy: primero las que empiezan por el primer término, después las que lo
 * tienen como palabra, después el resto.</p>
 */
@Repository
@RequiredArgsConstructor
public class JpaPersonaSugerenciaRepositoryAdapter implements PersonaSugerenciaRepository {

    private final EntityManager entityManager;
    private final PersonaChequeraGateway personaChequeraGateway;
    private final GetAllDocumentosUseCase getAllDocumentosUseCase;

    @Override
    public List<PersonaSugerencia> findByUsuarioAndTerms(Long userId, List<String> terms, int limite) {
        if (terms == null || terms.isEmpty()) {
            return List.of();
        }
        List<Integer> facultades = personaChequeraGateway.findFacultadesByUsuarioId(userId);
        if (facultades.isEmpty()) {
            return List.of();
        }
        Set<String> claves = new LinkedHashSet<>(
                personaChequeraGateway.findPersonaKeysByFacultades(facultades));
        if (claves.isEmpty()) {
            return List.of();
        }

        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = builder.createTupleQuery();
        Root<PersonaEntity> persona = query.from(PersonaEntity.class);

        List<Predicate> condiciones = new ArrayList<>();
        for (String term : terms) {
            String patron = "%" + escapeLike(term) + "%";
            condiciones.add(builder.or(
                    builder.like(persona.get("apellido"), patron, '!'),
                    builder.like(persona.get("nombre"), patron, '!')));
        }

        String primerTermino = escapeLike(terms.getFirst());
        Expression<Integer> prioridad = builder.<Integer>selectCase()
                .when(builder.like(persona.get("apellido"), primerTermino + "%", '!'), 0)
                .when(builder.like(persona.get("apellido"), "% " + primerTermino + "%", '!'), 1)
                .otherwise(2);

        query.multiselect(
                        persona.get("personaId").alias("personaId"),
                        persona.get("documentoId").alias("documentoId"),
                        persona.get("apellido").alias("apellido"),
                        persona.get("nombre").alias("nombre"))
                .where(condiciones.toArray(Predicate[]::new))
                .orderBy(builder.asc(prioridad),
                        builder.asc(persona.get("apellido")),
                        builder.asc(persona.get("nombre")),
                        builder.asc(persona.get("personaId")),
                        builder.asc(persona.get("documentoId")));

        List<Tuple> filas = entityManager.createQuery(query).getResultList();
        Map<Integer, String> documentos = documentos();
        List<PersonaSugerencia> sugerencias = new ArrayList<>();
        for (Tuple fila : filas) {
            BigDecimal personaId = fila.get("personaId", BigDecimal.class);
            Integer documentoId = fila.get("documentoId", Integer.class);
            if (personaId == null || documentoId == null
                    || !claves.contains(personaId.toPlainString() + "." + documentoId)) {
                continue;
            }
            sugerencias.add(new PersonaSugerencia(
                    personaId,
                    documentoId,
                    documentos.get(documentoId),
                    fila.get("apellido", String.class),
                    fila.get("nombre", String.class)));
            if (sugerencias.size() >= limite) {
                break;
            }
        }
        return sugerencias;
    }

    private Map<Integer, String> documentos() {
        return getAllDocumentosUseCase.getAllDocumentos().stream()
                .collect(Collectors.toMap(documento -> documento.getDocumentoId(), documento -> documento.getNombre(),
                        (a, b) -> a));
    }

    private static String escapeLike(String term) {
        return term.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

}
