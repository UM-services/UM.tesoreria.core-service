package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.adapter;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaEstado;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaFiltro;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaItem;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaPagina;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaResumen;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioJobEstado;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitudEstado;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioBandejaReader;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.ChequeraEnvioAltaEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioJobEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioSolicitudEntity;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioJobRepository;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioSolicitudRepository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraEntity;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.persistence.entity.DomicilioEntity;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity;
import um.tesoreria.core.hexagonal.sistema.tool.domain.ports.in.ToolUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Bandeja de control de envíos.
 *
 * <p>Combina dos fuentes sin DDL nuevo: el padrón {@code vw_chequera_alta} (todas las chequeras,
 * con {@code enviado} como fuente de verdad) y el ledger {@code chequera_envio_solicitud} (motivo,
 * fecha, origen e intentos de los envíos posteriores a su creación). El padrón se lee con
 * proyecciones de tupla y el detalle se pagina en el servidor.</p>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class JpaEnvioBandejaReaderAdapter implements EnvioBandejaReader {

    private static final byte NO_ENVIADA = 0;
    private static final List<EnvioSolicitudEstado> OMITIDAS = List.of(
            EnvioSolicitudEstado.OMITIDA,
            EnvioSolicitudEstado.SIN_CORREOS,
            EnvioSolicitudEstado.SIN_CUOTAS,
            EnvioSolicitudEstado.RETENIDA);

    private final EntityManager entityManager;
    private final ToolUseCase toolService;
    private final JpaEnvioSolicitudRepository solicitudRepository;
    private final JpaEnvioJobRepository jobRepository;

    @Override
    public List<EnvioBandejaResumen> resumen(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        List<AltaResumen> altas = leerAltas(lectivoId, facultadId, geograficaId);
        Map<Long, EnvioSolicitudEntity> solicitudes = leerSolicitudes(lectivoId, facultadId);
        Map<Alcance, EnvioJobEntity> jobs = leerJobsActivos(lectivoId, facultadId);

        Map<Alcance, Contadores> acumulados = new LinkedHashMap<>();
        for (AltaResumen alta : altas) {
            Contadores contadores = acumulados.computeIfAbsent(
                    new Alcance(alta.facultadId(), alta.geograficaId()), clave -> new Contadores());
            contadores.total++;
            EnvioSolicitudEntity solicitud = solicitudes.get(alta.chequeraId());
            if (alta.enviada()) {
                contadores.enviadas++;
            } else if (esFallida(solicitud)) {
                contadores.fallidas++;
            } else if (esOmitida(solicitud)) {
                contadores.omitidas++;
            } else {
                contadores.pendientes++;
                if (!hayCorreoValido(alta.emailPersonal(), alta.emailInstitucional())) {
                    contadores.sinCorreo++;
                }
            }
            if (solicitud != null && solicitud.getEnviadoAt() != null
                    && (contadores.ultimoEnvio == null
                    || solicitud.getEnviadoAt().isAfter(contadores.ultimoEnvio))) {
                contadores.ultimoEnvio = solicitud.getEnviadoAt();
            }
        }
        jobs.forEach((alcance, job) -> {
            Contadores contadores = acumulados.get(alcance);
            if (contadores != null) {
                contadores.jobId = job.getJobId();
                contadores.jobEstado = job.getEstado() == null ? null : job.getEstado().name();
            }
        });

        return acumulados.entrySet().stream()
                .map(entry -> resumen(lectivoId, entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingLong(EnvioBandejaResumen::pendientes).reversed()
                        .thenComparing(EnvioBandejaResumen::facultadId,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(EnvioBandejaResumen::geograficaId,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    public EnvioBandejaPagina items(EnvioBandejaFiltro filtro) {
        Set<Long> incluir = null;
        Set<Long> excluir = null;
        if (filtro.getEstado() != null) {
            switch (filtro.getEstado()) {
                case FALLIDA -> incluir = chequeraIdsPorEstado(filtro,
                        List.of(EnvioSolicitudEstado.FALLIDO));
                case OMITIDA -> incluir = chequeraIdsPorEstado(filtro, OMITIDAS);
                case PENDIENTE -> {
                    List<EnvioSolicitudEstado> noPendientes = new ArrayList<>(OMITIDAS);
                    noPendientes.add(EnvioSolicitudEstado.FALLIDO);
                    excluir = chequeraIdsPorEstado(filtro, noPendientes);
                }
                case ENVIADA -> {
                    // El predicado de `enviado` alcanza: el flag es la fuente de verdad.
                }
            }
            if (incluir != null && incluir.isEmpty()) {
                return EnvioBandejaPagina.vacia(filtro.getPage(), filtro.getSize());
            }
        }

        long total = contar(filtro, incluir, excluir);
        if (total == 0) {
            return EnvioBandejaPagina.vacia(filtro.getPage(), filtro.getSize());
        }

        List<EnvioBandejaItem> items = leerPagina(filtro, incluir, excluir);
        int totalPaginas = (int) Math.ceil((double) total / filtro.getSize());
        return new EnvioBandejaPagina(items, filtro.getPage(), filtro.getSize(), total, totalPaginas);
    }

    private List<AltaResumen> leerAltas(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = builder.createTupleQuery();
        Root<ChequeraEnvioAltaEntity> alta = query.from(ChequeraEnvioAltaEntity.class);
        Join<ChequeraEnvioAltaEntity, DomicilioEntity> domicilio = alta.join("domicilio", JoinType.LEFT);

        query.multiselect(
                        alta.get("chequeraId").alias("chequeraId"),
                        alta.get("facultadId").alias("facultadId"),
                        alta.get("geograficaId").alias("geograficaId"),
                        domicilio.get("emailPersonal").alias("emailPersonal"),
                        domicilio.get("emailInstitucional").alias("emailInstitucional"),
                        alta.get("enviado").alias("enviado"))
                .where(alcance(builder, alta, lectivoId, facultadId, geograficaId));

        List<AltaResumen> altas = new ArrayList<>();
        for (Tuple fila : entityManager.createQuery(query).getResultList()) {
            Byte enviado = fila.get("enviado", Byte.class);
            altas.add(new AltaResumen(
                    fila.get("chequeraId", Long.class),
                    fila.get("facultadId", Integer.class),
                    fila.get("geograficaId", Integer.class),
                    fila.get("emailPersonal", String.class),
                    fila.get("emailInstitucional", String.class),
                    enviado != null && enviado != NO_ENVIADA));
        }
        return altas;
    }

    private Map<Long, EnvioSolicitudEntity> leerSolicitudes(Integer lectivoId, Integer facultadId) {
        List<EnvioSolicitudEntity> solicitudes = facultadId == null
                ? solicitudRepository.findAllByLectivoId(lectivoId)
                : solicitudRepository.findAllByLectivoIdAndFacultadId(lectivoId, facultadId);
        return solicitudes.stream().collect(Collectors.toMap(
                EnvioSolicitudEntity::getChequeraId, Function.identity(), (uno, otro) -> uno));
    }

    private Map<Alcance, EnvioJobEntity> leerJobsActivos(Integer lectivoId, Integer facultadId) {
        List<EnvioJobEstado> activos = List.of(EnvioJobEstado.PENDIENTE, EnvioJobEstado.EN_PROCESO);
        Map<Alcance, EnvioJobEntity> jobs = new LinkedHashMap<>();
        for (EnvioJobEntity job : jobRepository.findAllByLectivoIdAndEstadoInOrderByJobIdDesc(
                lectivoId, activos)) {
            if (facultadId != null && !Objects.equals(job.getFacultadId(), facultadId)) {
                continue;
            }
            jobs.putIfAbsent(new Alcance(job.getFacultadId(), job.getGeograficaId()), job);
        }
        return jobs;
    }

    private Set<Long> chequeraIdsPorEstado(EnvioBandejaFiltro filtro, List<EnvioSolicitudEstado> estados) {
        List<EnvioSolicitudEntity> solicitudes = filtro.getFacultadId() == null
                ? solicitudRepository.findAllByLectivoIdAndEstadoIn(filtro.getLectivoId(), estados)
                : solicitudRepository.findAllByLectivoIdAndFacultadIdAndEstadoIn(
                        filtro.getLectivoId(), filtro.getFacultadId(), estados);
        return solicitudes.stream()
                .map(EnvioSolicitudEntity::getChequeraId)
                .collect(Collectors.toSet());
    }

    private long contar(EnvioBandejaFiltro filtro, Set<Long> incluir, Set<Long> excluir) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = builder.createQuery(Long.class);
        Root<ChequeraEnvioAltaEntity> alta = query.from(ChequeraEnvioAltaEntity.class);
        Join<ChequeraEnvioAltaEntity, PersonaEntity> persona = alta.join("persona", JoinType.INNER);

        query.select(builder.count(alta))
                .where(predicados(builder, alta, persona, filtro, incluir, excluir));
        return entityManager.createQuery(query).getSingleResult();
    }

    private List<EnvioBandejaItem> leerPagina(EnvioBandejaFiltro filtro, Set<Long> incluir,
                                              Set<Long> excluir) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = builder.createTupleQuery();
        Root<ChequeraEnvioAltaEntity> alta = query.from(ChequeraEnvioAltaEntity.class);
        Join<ChequeraEnvioAltaEntity, PersonaEntity> persona = alta.join("persona", JoinType.INNER);
        Join<ChequeraEnvioAltaEntity, TipoChequeraEntity> tipoChequera =
                alta.join("tipoChequera", JoinType.INNER);
        Join<ChequeraEnvioAltaEntity, DomicilioEntity> domicilio =
                alta.join("domicilio", JoinType.LEFT);

        query.multiselect(
                        alta.get("chequeraId").alias("chequeraId"),
                        alta.get("facultadId").alias("facultadId"),
                        alta.get("tipoChequeraId").alias("tipoChequeraId"),
                        alta.get("chequeraSerieId").alias("chequeraSerieId"),
                        alta.get("geograficaId").alias("geograficaId"),
                        alta.get("personaId").alias("personaId"),
                        alta.get("documentoId").alias("documentoId"),
                        persona.get("apellido").alias("apellido"),
                        persona.get("nombre").alias("nombre"),
                        tipoChequera.get("nombre").alias("tipoChequera"),
                        domicilio.get("emailPersonal").alias("emailPersonal"),
                        domicilio.get("emailInstitucional").alias("emailInstitucional"),
                        alta.get("enviado").alias("enviado"))
                .where(predicados(builder, alta, persona, filtro, incluir, excluir))
                .orderBy(builder.asc(persona.get("apellido")),
                        builder.asc(persona.get("nombre")),
                        builder.asc(alta.get("chequeraSerieId")));

        List<Tuple> filas = entityManager.createQuery(query)
                .setFirstResult(filtro.getPage() * filtro.getSize())
                .setMaxResults(filtro.getSize())
                .getResultList();

        List<Long> ids = filas.stream().map(fila -> fila.get("chequeraId", Long.class)).toList();
        Map<Long, EnvioSolicitudEntity> solicitudes = ids.isEmpty()
                ? Map.of()
                : solicitudRepository.findAllByChequeraIdIn(ids).stream().collect(Collectors.toMap(
                EnvioSolicitudEntity::getChequeraId, Function.identity(), (uno, otro) -> uno));

        List<EnvioBandejaItem> items = new ArrayList<>(filas.size());
        for (Tuple fila : filas) {
            Long chequeraId = fila.get("chequeraId", Long.class);
            Byte enviado = fila.get("enviado", Byte.class);
            boolean enviada = enviado != null && enviado != NO_ENVIADA;
            EnvioSolicitudEntity solicitud = solicitudes.get(chequeraId);
            String emailPersonal = fila.get("emailPersonal", String.class);
            String emailInstitucional = fila.get("emailInstitucional", String.class);
            items.add(new EnvioBandejaItem(
                    chequeraId,
                    fila.get("facultadId", Integer.class),
                    fila.get("tipoChequeraId", Integer.class),
                    fila.get("chequeraSerieId", Long.class),
                    fila.get("geograficaId", Integer.class),
                    fila.get("personaId", BigDecimal.class),
                    fila.get("documentoId", Integer.class),
                    nombre(fila.get("apellido", String.class), fila.get("nombre", String.class)),
                    fila.get("tipoChequera", String.class),
                    emailPersonal,
                    emailInstitucional,
                    esValido(emailPersonal),
                    esValido(emailInstitucional),
                    estado(enviada, solicitud),
                    motivo(enviada, solicitud),
                    solicitud == null ? null : solicitud.getEnviadoAt(),
                    origen(enviada, solicitud),
                    solicitud == null ? 0 : solicitud.getIntentos(),
                    solicitud == null ? null : solicitud.getUltimoError()));
        }
        return items;
    }

    private List<Predicate> predicados(CriteriaBuilder builder, Root<ChequeraEnvioAltaEntity> alta,
                                       Join<ChequeraEnvioAltaEntity, PersonaEntity> persona,
                                       EnvioBandejaFiltro filtro, Set<Long> incluir, Set<Long> excluir) {
        List<Predicate> predicados = new ArrayList<>();
        predicados.add(alcance(builder, alta, filtro.getLectivoId(), filtro.getFacultadId(),
                filtro.getGeograficaId()));

        if (filtro.getEstado() != null) {
            switch (filtro.getEstado()) {
                case ENVIADA -> predicados.add(builder.notEqual(alta.<Byte>get("enviado"), NO_ENVIADA));
                case PENDIENTE -> {
                    predicados.add(builder.equal(alta.<Byte>get("enviado"), NO_ENVIADA));
                    if (excluir != null && !excluir.isEmpty()) {
                        predicados.add(builder.not(alta.get("chequeraId").in(excluir)));
                    }
                }
                case FALLIDA, OMITIDA -> {
                    predicados.add(builder.equal(alta.<Byte>get("enviado"), NO_ENVIADA));
                    if (incluir != null && !incluir.isEmpty()) {
                        predicados.add(alta.get("chequeraId").in(incluir));
                    }
                }
            }
        }

        String texto = filtro.getTexto() == null ? null : filtro.getTexto().trim();
        if (texto != null && !texto.isEmpty()) {
            String patron = "%" + texto.toLowerCase() + "%";
            Predicate porNombre = builder.or(
                    builder.like(builder.lower(persona.get("apellido")), patron),
                    builder.like(builder.lower(persona.get("nombre")), patron));
            Integer documento = entero(texto);
            predicados.add(documento == null
                    ? porNombre
                    : builder.or(porNombre, builder.equal(alta.get("documentoId"), documento)));
        }
        return predicados;
    }

    private Predicate alcance(CriteriaBuilder builder, Root<ChequeraEnvioAltaEntity> alta,
                              Integer lectivoId, Integer facultadId, Integer geograficaId) {
        List<Predicate> predicados = new ArrayList<>();
        predicados.add(builder.equal(alta.get("lectivoId"), lectivoId));
        if (facultadId != null) {
            predicados.add(builder.equal(alta.get("facultadId"), facultadId));
        }
        if (geograficaId != null) {
            predicados.add(builder.equal(alta.get("geograficaId"), geograficaId));
        }
        return builder.and(predicados.toArray(Predicate[]::new));
    }

    private EnvioBandejaResumen resumen(Integer lectivoId, Alcance alcance, Contadores contadores) {
        return new EnvioBandejaResumen(
                lectivoId,
                alcance.facultadId(),
                alcance.geograficaId(),
                contadores.total,
                contadores.enviadas,
                contadores.pendientes,
                contadores.sinCorreo,
                contadores.fallidas,
                contadores.omitidas,
                contadores.ultimoEnvio,
                contadores.jobId,
                contadores.jobEstado);
    }

    private static EnvioBandejaEstado estado(boolean enviada, EnvioSolicitudEntity solicitud) {
        if (enviada) {
            return EnvioBandejaEstado.ENVIADA;
        }
        if (solicitud == null) {
            return EnvioBandejaEstado.PENDIENTE;
        }
        return switch (solicitud.getEstado()) {
            case FALLIDO -> EnvioBandejaEstado.FALLIDA;
            case OMITIDA, SIN_CORREOS, SIN_CUOTAS, RETENIDA -> EnvioBandejaEstado.OMITIDA;
            case ENVIADO -> EnvioBandejaEstado.ENVIADA;
            case PENDIENTE, ENVIANDO -> EnvioBandejaEstado.PENDIENTE;
        };
    }

    private static String motivo(boolean enviada, EnvioSolicitudEntity solicitud) {
        if (enviada || solicitud == null) {
            return null;
        }
        return switch (solicitud.getEstado()) {
            case FALLIDO, OMITIDA, SIN_CORREOS, SIN_CUOTAS, RETENIDA -> solicitud.getEstado().name();
            default -> null;
        };
    }

    private static String origen(boolean enviada, EnvioSolicitudEntity solicitud) {
        if (solicitud != null && solicitud.getOrigen() != null && !solicitud.getOrigen().isBlank()) {
            return solicitud.getOrigen();
        }
        return enviada ? "HISTORICO" : null;
    }

    private static boolean esFallida(EnvioSolicitudEntity solicitud) {
        return solicitud != null && solicitud.getEstado() == EnvioSolicitudEstado.FALLIDO;
    }

    private static boolean esOmitida(EnvioSolicitudEntity solicitud) {
        return solicitud != null && OMITIDAS.contains(solicitud.getEstado());
    }

    private boolean hayCorreoValido(String emailPersonal, String emailInstitucional) {
        return esValido(emailPersonal) || esValido(emailInstitucional);
    }

    private boolean esValido(String email) {
        return email != null && !email.isBlank() && Boolean.TRUE.equals(toolService.mailValidate(email.trim()));
    }

    private static String nombre(String apellido, String nombre) {
        String apellidoTexto = apellido == null ? "" : apellido.trim();
        String nombreTexto = nombre == null ? "" : nombre.trim();
        if (apellidoTexto.isEmpty() && nombreTexto.isEmpty()) {
            return "";
        }
        return apellidoTexto + ", " + nombreTexto;
    }

    private static Integer entero(String texto) {
        try {
            return Integer.valueOf(texto);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private record Alcance(Integer facultadId, Integer geograficaId) {
    }

    private record AltaResumen(Long chequeraId, Integer facultadId, Integer geograficaId,
                               String emailPersonal, String emailInstitucional, boolean enviada) {
    }

    private static final class Contadores {
        private long total;
        private long enviadas;
        private long pendientes;
        private long sinCorreo;
        private long fallidas;
        private long omitidas;
        private OffsetDateTime ultimoEnvio;
        private Long jobId;
        private String jobEstado;
    }
}
