package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorListadoItem;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorListadoPagina;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorSede;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.EstadoBorrador;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PaginaBorradores;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PersonaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ResumenBorradoresSede;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.BorradorChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCatalogoGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionPersonaGateway;

import java.math.BigDecimal;
import java.text.Collator;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Consultas de borradores ABIERTO para la exportación por facultad y sede.
 *
 * <p>La sede de un borrador no está persistida: se deriva del tipo de chequera, igual que
 * {@code chequera_serie.geografica} (ver {@link BorradorEmisionService#sedeEmision}).</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BorradorConsultaService {

    private final BorradorChequeraRepository borradorRepository;
    private final BorradorEmisionService borradorEmisionService;
    private final EmisionCatalogoGateway catalogoGateway;
    private final EmisionPersonaGateway personaGateway;

    @Transactional(readOnly = true)
    public BorradorListadoPagina listar(Integer lectivoId, Integer facultadId, Integer geograficaId,
                                        Integer pageRequest, Integer sizeRequest) {
        if (lectivoId == null || facultadId == null || geograficaId == null) {
            return new BorradorListadoPagina(List.of(), 0, 0, 0);
        }
        int page = pageRequest == null || pageRequest < 0 ? 0 : pageRequest;
        int size = sizeRequest == null || sizeRequest <= 0 ? 20 : Math.min(sizeRequest, 200);
        List<Integer> tipos = tiposDeSede(geograficaId);
        PaginaBorradores pagina = borradorRepository.findAllByLectivoIdAndFacultadIdAndTipoChequeraIdInAndEstado(
                lectivoId, facultadId, tipos, EstadoBorrador.ABIERTO, page, size);
        if (pagina.items().isEmpty()) {
            return new BorradorListadoPagina(List.of(), pagina.total(), page, size);
        }

        Map<Integer, String> facultades = facultades();
        Map<Integer, String> geograficas = geograficas();
        Map<Integer, String> tiposNombre = tiposNombre();
        Map<Integer, String> lectivos = lectivos();
        Map<String, PersonaEmision> personas = personas(pagina.items());
        Map<String, String> usuarios = usuarios(pagina.items());

        List<BorradorListadoItem> items = pagina.items().stream()
                .map(borrador -> {
                    PersonaEmision persona = personas.get(clavePersona(borrador.getPersonaId(),
                            borrador.getDocumentoId()));
                    return new BorradorListadoItem(
                            borrador.getBorradorId(),
                            borrador.getEstado() == null ? null : borrador.getEstado().name(),
                            borrador.getPersonaId(),
                            borrador.getDocumentoId(),
                            persona == null ? null : persona.getApellido(),
                            persona == null ? null : persona.getNombre(),
                            borrador.getFacultadId(),
                            facultades.get(borrador.getFacultadId()),
                            borrador.getGeograficaId(),
                            geograficas.get(borrador.getGeograficaId()),
                            borrador.getTipoChequeraId(),
                            tiposNombre.get(borrador.getTipoChequeraId()),
                            borrador.getLectivoId(),
                            lectivos.get(borrador.getLectivoId()),
                            borrador.getAlternativaId(),
                            borrador.getArancelTipoId(),
                            borrador.getChequeraSerieId(),
                            borrador.totalBorrador(),
                            borrador.getUsuarioId(),
                            usuarios.get(borrador.getUsuarioId()),
                            borrador.getCreatedAt(),
                            borrador.getUpdatedAt());
                })
                .toList();
        return new BorradorListadoPagina(items, pagina.total(), page, size);
    }

    @Transactional(readOnly = true)
    public long contar(Integer facultadId, Integer lectivoId, Integer geograficaId) {
        if (facultadId == null || lectivoId == null || geograficaId == null) {
            return 0;
        }
        return borradorRepository.countByLectivoIdAndFacultadIdAndTipoChequeraIdInAndEstado(lectivoId, facultadId,
                tiposDeSede(geograficaId), EstadoBorrador.ABIERTO);
    }

    @Transactional(readOnly = true)
    public List<ResumenBorradoresSede> resumenLectivo(Integer lectivoId) {
        if (lectivoId == null) {
            return List.of();
        }
        Map<Integer, Integer> sedePorTipo = sedePorTipo();
        List<BorradorSede> sedes = borradorRepository.findAllSedesByLectivoIdAndEstado(lectivoId,
                EstadoBorrador.ABIERTO);

        Map<SedeKey, Long> conteo = new LinkedHashMap<>();
        for (BorradorSede borrador : sedes) {
            Integer geograficaId = sedePorTipo.get(borrador.tipoChequeraId());
            if (borrador.facultadId() == null || geograficaId == null) {
                log.debug("Borrador con facultad/sede sin resolver: {}", borrador);
                continue;
            }
            conteo.merge(new SedeKey(borrador.facultadId(), geograficaId), 1L, Long::sum);
        }
        if (conteo.isEmpty()) {
            return List.of();
        }

        Map<Integer, String> facultades = facultades();
        Map<Integer, String> geograficas = geograficas();
        return conteo.entrySet().stream()
                .map(entry -> new ResumenBorradoresSede(
                        entry.getKey().facultadId(),
                        facultades.get(entry.getKey().facultadId()),
                        entry.getKey().geograficaId(),
                        geograficas.get(entry.getKey().geograficaId()),
                        entry.getValue()))
                .sorted(Comparator.comparing(ResumenBorradoresSede::facultadId)
                        .thenComparing(ResumenBorradoresSede::geograficaId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BorradorChequera> listarPorSede(Integer facultadId, Integer lectivoId, Integer geograficaId) {
        if (facultadId == null || lectivoId == null || geograficaId == null) {
            return List.of();
        }
        Integer sede = geograficaId;
        Map<Integer, Integer> sedePorTipo = sedePorTipo();
        Collator collator = Collator.getInstance(Locale.forLanguageTag("es-AR"));
        collator.setStrength(Collator.PRIMARY);
        Comparator<String> texto = (a, b) -> collator.compare(a == null ? "" : a, b == null ? "" : b);
        return borradorRepository.findAllByLectivoIdAndFacultadIdAndEstado(lectivoId, facultadId,
                        EstadoBorrador.ABIERTO).stream()
                .filter(borrador -> Objects.equals(sedePorTipo.get(borrador.getTipoChequeraId()), sede))
                .map(borradorEmisionService::enriquecerParaConsulta)
                .sorted(Comparator
                        .comparing(BorradorChequera::getPersonaApellido, texto)
                        .thenComparing(BorradorChequera::getPersonaNombre, texto)
                        .thenComparing(BorradorChequera::getBorradorId))
                .toList();
    }

    private Map<Integer, Integer> sedePorTipo() {
        Map<Integer, Integer> sedePorTipo = new LinkedHashMap<>();
        for (var tipo : catalogoGateway.tiposChequera()) {
            if (tipo.getTipoChequeraId() != null && tipo.getGeograficaId() != null) {
                sedePorTipo.putIfAbsent(tipo.getTipoChequeraId(), tipo.getGeograficaId());
            }
        }
        return sedePorTipo;
    }

    private Map<Integer, String> facultades() {
        Map<Integer, String> facultades = new LinkedHashMap<>();
        for (var facultad : catalogoGateway.facultades()) {
            if (facultad.facultadId() != null) {
                facultades.putIfAbsent(facultad.facultadId(), facultad.nombre());
            }
        }
        return facultades;
    }

    private Map<Integer, String> geograficas() {
        Map<Integer, String> geograficas = new LinkedHashMap<>();
        for (var geografica : catalogoGateway.geograficas()) {
            if (geografica.geograficaId() != null) {
                geograficas.putIfAbsent(geografica.geograficaId(), geografica.nombre());
            }
        }
        return geograficas;
    }

    private List<Integer> tiposDeSede(Integer geograficaId) {
        return sedePorTipo().entrySet().stream()
                .filter(entry -> Objects.equals(entry.getValue(), geograficaId))
                .map(Map.Entry::getKey)
                .toList();
    }

    private Map<Integer, String> tiposNombre() {
        Map<Integer, String> tipos = new LinkedHashMap<>();
        for (var tipo : catalogoGateway.tiposChequera()) {
            if (tipo.getTipoChequeraId() != null) {
                tipos.putIfAbsent(tipo.getTipoChequeraId(), tipo.getNombre());
            }
        }
        return tipos;
    }

    private Map<Integer, String> lectivos() {
        Map<Integer, String> lectivos = new LinkedHashMap<>();
        for (var lectivo : catalogoGateway.lectivos()) {
            if (lectivo.lectivoId() != null) {
                lectivos.putIfAbsent(lectivo.lectivoId(), lectivo.nombre());
            }
        }
        return lectivos;
    }

    private Map<String, PersonaEmision> personas(List<BorradorChequera> borradores) {
        List<String> claves = borradores.stream()
                .map(borrador -> clavePersona(borrador.getPersonaId(), borrador.getDocumentoId()))
                .distinct()
                .toList();
        if (claves.isEmpty()) {
            return Map.of();
        }
        return personaGateway.personas(claves);
    }

    private Map<String, String> usuarios(List<BorradorChequera> borradores) {
        Map<String, String> usuarios = new LinkedHashMap<>();
        borradores.stream()
                .map(BorradorChequera::getUsuarioId)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(usuarioId -> !usuarioId.isEmpty())
                .distinct()
                .forEach(usuarioId -> usuarios.put(usuarioId, personaGateway.nombreUsuario(usuarioId)));
        return usuarios;
    }

    private static String clavePersona(BigDecimal personaId, Integer documentoId) {
        return (personaId == null ? "" : personaId.toPlainString()) + "." + (documentoId == null ? "" : documentoId);
    }

    private record SedeKey(Integer facultadId, Integer geograficaId) {
    }
}
