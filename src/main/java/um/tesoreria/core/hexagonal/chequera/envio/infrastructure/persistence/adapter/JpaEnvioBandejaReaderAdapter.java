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

    private static final List<EnvioSolicitudEstado> OMITIDAS = List.of(
            EnvioSolicitudEstado.OMITIDA,
            EnvioSolicitudEstado.SIN_CORREOS,
            EnvioSolicitudEstado.SIN_CUOTAS,
            EnvioSolicitudEstado.RETENIDA);

    private final EntityManager entityManager;
    private final JpaEnvioSolicitudRepository solicitudRepository;
    private final JpaEnvioJobRepository jobRepository;
    private final ChequeraEnvioAltaEnricher enricher;

    @Override
    public List<EnvioBandejaResumen> resumen(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        List<ChequeraEnvioAlta> altas = leerAltas(lectivoId, facultadId, geograficaId);
        Map<Long, EnvioSolicitudEntity> solicitudes = leerSolicitudes(lectivoId, facultadId);
        Map<Alcance, EnvioJobEntity> jobs = leerJobsActivos(lectivoId, facultadId);

        Map<Alcance, Contadores> acumulados = new LinkedHashMap<>();
        for (ChequeraEnvioAlta alta : altas) {
            Contadores contadores = acumulados.computeIfAbsent(
                    new Alcance(alta.facultadId(), alta.geograficaId()), clave -> new Contadores());
            contadores.total++;
            EnvioSolicitudEntity solicitud = solicitudes.get(alta.chequeraId());
            if (alta.enviado()) {
                contadores.enviadas++;
            } else if (esFallida(solicitud)) {
                contadores.fallidas++;
            } else if (esOmitida(solicitud)) {
                contadores.omitidas++;
            } else {
                contadores.pendientes++;
                if (!alta.hayCorreoValido()) {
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

        final Set<Long> incluirFinal = incluir;
        final Set<Long> excluirFinal = excluir;
        List<ChequeraEnvioAlta> filtradas = leerAltas(filtro.getLectivoId(), filtro.getFacultadId(),
                filtro.getGeograficaId()).stream()
                .filter(alta -> cumpleEstado(alta, filtro.getEstado(), incluirFinal, excluirFinal))
                .filter(alta -> cumpleTexto(alta, filtro.getTexto()))
                .sorted(ChequeraEnvioAltaEnricher.ORDEN)
                .toList();
        long total = filtradas.size();
        if (total == 0) {
            return EnvioBandejaPagina.vacia(filtro.getPage(), filtro.getSize());
        }

        int desde = Math.min(filtro.getPage() * filtro.getSize(), filtradas.size());
        int hasta = Math.min(desde + filtro.getSize(), filtradas.size());
        List<ChequeraEnvioAlta> pagina = filtradas.subList(desde, hasta);
        List<Long> ids = pagina.stream().map(ChequeraEnvioAlta::chequeraId).toList();
        Map<Long, EnvioSolicitudEntity> solicitudes = ids.isEmpty()
                ? Map.of()
                : solicitudRepository.findAllByChequeraIdIn(ids).stream().collect(Collectors.toMap(
                EnvioSolicitudEntity::getChequeraId, Function.identity(), (uno, otro) -> uno));

        List<EnvioBandejaItem> items = new ArrayList<>(pagina.size());
        for (ChequeraEnvioAlta alta : pagina) {
            boolean enviada = alta.enviado();
            EnvioSolicitudEntity solicitud = solicitudes.get(alta.chequeraId());
            items.add(new EnvioBandejaItem(
                    alta.chequeraId(),
                    alta.facultadId(),
                    alta.tipoChequeraId(),
                    alta.chequeraSerieId(),
                    alta.geograficaId(),
                    alta.personaId(),
                    alta.documentoId(),
                    nombre(alta.apellido(), alta.nombre()),
                    alta.tipoChequera(),
                    alta.emailPersonal(),
                    alta.emailInstitucional(),
                    alta.emailPersonalValido(),
                    alta.emailInstitucionalValido(),
                    estado(enviada, solicitud),
                    motivo(enviada, solicitud),
                    solicitud == null ? null : solicitud.getEnviadoAt(),
                    origen(enviada, solicitud),
                    solicitud == null ? 0 : solicitud.getIntentos(),
                    solicitud == null ? null : solicitud.getUltimoError()));
        }
        int totalPaginas = (int) Math.ceil((double) total / filtro.getSize());
        return new EnvioBandejaPagina(items, filtro.getPage(), filtro.getSize(), total, totalPaginas);
    }

    private List<ChequeraEnvioAlta> leerAltas(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = builder.createTupleQuery();
        Root<ChequeraEnvioAltaEntity> alta = query.from(ChequeraEnvioAltaEntity.class);
        List<jakarta.persistence.criteria.Predicate> predicados = new ArrayList<>();
        predicados.add(builder.equal(alta.get("lectivoId"), lectivoId));
        if (facultadId != null) {
            predicados.add(builder.equal(alta.get("facultadId"), facultadId));
        }
        if (geograficaId != null) {
            predicados.add(builder.equal(alta.get("geograficaId"), geograficaId));
        }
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
                .where(builder.and(predicados.toArray(jakarta.persistence.criteria.Predicate[]::new)));

        List<ChequeraEnvioAltaEntity> entities = new ArrayList<>();
        for (Tuple fila : entityManager.createQuery(query).getResultList()) {
            entities.add(entity(fila));
        }
        return enricher.enrich(entities);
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

    private boolean cumpleEstado(ChequeraEnvioAlta alta, EnvioBandejaEstado estado,
                                 Set<Long> incluir, Set<Long> excluir) {
        if (estado == null) {
            return true;
        }
        return switch (estado) {
            case ENVIADA -> alta.enviado();
            case PENDIENTE -> !alta.enviado() && (excluir == null || !excluir.contains(alta.chequeraId()));
            case FALLIDA, OMITIDA -> !alta.enviado()
                    && (incluir == null || incluir.contains(alta.chequeraId()));
        };
    }

    private boolean cumpleTexto(ChequeraEnvioAlta alta, String textoFiltro) {
        String texto = textoFiltro == null ? null : textoFiltro.trim();
        if (texto == null || texto.isEmpty()) {
            return true;
        }
        String patron = texto.toLowerCase();
        boolean porNombre = contiene(alta.apellido(), patron) || contiene(alta.nombre(), patron);
        Integer documento = entero(texto);
        return porNombre || (documento != null && Objects.equals(alta.documentoId(), documento));
    }

    private static boolean contiene(String valor, String patron) {
        return valor != null && valor.toLowerCase().contains(patron);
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
