package um.tesoreria.core.hexagonal.chequera.proceso.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;
import um.tesoreria.core.hexagonal.chequera.proceso.application.exception.ProcesoException;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.BloqueoProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.FiltroProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ParAlcance;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequera;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequeraDetalle;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoEstado;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoOrigen;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.in.ProcesoChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.out.ProcesoChequeraGateway;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.out.ProcesoChequeraRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcesoChequeraService implements ProcesoChequeraUseCase {

    public static final String PROCESO_FILTRO_INCOMPLETO = "PROCESO_FILTRO_INCOMPLETO";
    public static final String PROCESO_ALCANCE_EN_CURSO = "PROCESO_ALCANCE_EN_CURSO";
    public static final String PROCESO_INEXISTENTE = "PROCESO_INEXISTENTE";
    public static final String PROCESO_NO_CANCELABLE = "PROCESO_NO_CANCELABLE";
    public static final String PROCESO_NO_REANUDABLE = "PROCESO_NO_REANUDABLE";
    public static final String PROCESO_CLASE_NO_ENVIABLE = "PROCESO_CLASE_NO_ENVIABLE";
    public static final String TIPO_PROCESO = "PROCESO";

    private static final Set<Integer> CLASES_ENVIABLES = Set.of(2, 5);

    private final ProcesoChequeraRepository repository;
    private final ProcesoChequeraGateway gateway;
    private final TransactionOperations transaction;

    @Override
    public List<ProcesoChequera> iniciar(FiltroProceso filtro, Long usuarioId) {
        validar(filtro);
        List<ParAlcance> pares = deduplicar(filtro.getPares());

        // Pre-chequeo legible; la garantía real es la unicidad de chequera_alcance_lock.
        for (ParAlcance par : pares) {
            gateway.ocupado(filtro.getLectivoId(), par.facultadId(), par.geograficaId()).ifPresent(lock -> {
                throw new ProcesoException(PROCESO_ALCANCE_EN_CURSO,
                        "La unidad académica " + par.facultadId() + " y la sede " + par.geograficaId()
                                + " ya tienen un trabajo en curso (" + lock.getTipo() + ")");
            });
        }

        String login = login(usuarioId);
        try {
            return Objects.requireNonNull(transaction.execute(status -> pares.stream()
                    .map(par -> crear(filtro, par, usuarioId, login))
                    .toList()));
        } catch (DataIntegrityViolationException e) {
            throw new ProcesoException(PROCESO_ALCANCE_EN_CURSO,
                    "Otro operador tomó el alcance seleccionado; refresque y vuelva a intentar");
        }
    }

    @Override
    public ProcesoChequeraDetalle consultar(Long procesoId) {
        ProcesoChequera proceso = buscar(procesoId);
        return ProcesoChequeraDetalle.builder()
                .proceso(proceso)
                .estadoEmision(estadoEmision(proceso))
                .estadoDebitos(estadoEnvio(proceso.getJobDebitosId()))
                .estadoMailing(estadoEnvio(proceso.getJobMailingId()))
                .build();
    }

    @Override
    public ProcesoChequera cancelar(Long procesoId) {
        ProcesoChequera proceso = buscar(procesoId);
        if (proceso.getEstado().terminal()) {
            throw new ProcesoException(PROCESO_NO_CANCELABLE,
                    "El proceso " + procesoId + " ya está " + proceso.getEstado());
        }
        cancelarHijoEmision(proceso);
        cancelarHijoEnvio(proceso.getJobDebitosId());
        cancelarHijoEnvio(proceso.getJobMailingId());

        proceso.setEstado(ProcesoEstado.CANCELADO);
        proceso.setFinalizado(ahora());
        proceso.setHeartbeat(ahora());
        proceso.setMensaje("Cancelado por el usuario");
        ProcesoChequera actualizado = repository.update(proceso);
        gateway.liberar(proceso.getLectivoId(), proceso.getFacultadId(), proceso.getGeograficaId());
        return actualizado;
    }

    @Override
    public ProcesoChequera reanudar(Long procesoId, Long usuarioId) {
        ProcesoChequera proceso = buscar(procesoId);
        if (!proceso.getEstado().terminal()) {
            throw new ProcesoException(PROCESO_NO_REANUDABLE,
                    "El proceso " + procesoId + " todavía está en curso (" + proceso.getEstado() + ")");
        }
        gateway.ocupado(proceso.getLectivoId(), proceso.getFacultadId(), proceso.getGeograficaId())
                .ifPresent(lock -> {
                    if (!TIPO_PROCESO.equals(lock.getTipo())) {
                        throw new ProcesoException(PROCESO_ALCANCE_EN_CURSO,
                                "El alcance lo está usando otro trabajo (" + lock.getTipo() + ")");
                    }
                });
        if (gateway.ocupado(proceso.getLectivoId(), proceso.getFacultadId(), proceso.getGeograficaId()).isEmpty()) {
            try {
                gateway.tomar(proceso.getLectivoId(), proceso.getFacultadId(), proceso.getGeograficaId(),
                        TIPO_PROCESO, procesoId, login(usuarioId));
            } catch (DataIntegrityViolationException e) {
                throw new ProcesoException(PROCESO_ALCANCE_EN_CURSO,
                        "Otro operador tomó el alcance; refresque y vuelva a intentar");
            }
        }

        proceso.setEstado(ProcesoEstado.PENDIENTE);
        proceso.setJobEmisionId(null);
        proceso.setJobDebitosId(null);
        proceso.setJobMailingId(null);
        proceso.setDebitosOk(0);
        proceso.setDebitosError(0);
        proceso.setEnviadasOk(0);
        proceso.setEnviadasOmitidas(0);
        proceso.setEnviadasError(0);
        proceso.setFinalizado(null);
        proceso.setMensaje(null);
        proceso.setHeartbeat(ahora());
        return repository.update(proceso);
    }

    @Override
    public List<ProcesoChequera> pendientes() {
        return repository.findPendientes();
    }

    @Override
    public List<ProcesoChequera> historial(Integer lectivoId) {
        if (lectivoId == null) {
            throw new ProcesoException(PROCESO_FILTRO_INCOMPLETO, "Debe indicar el lectivo");
        }
        return repository.findRecentByLectivo(lectivoId);
    }

    private ProcesoChequera crear(FiltroProceso filtro, ParAlcance par, Long usuarioId, String login) {
        gateway.tomar(filtro.getLectivoId(), par.facultadId(), par.geograficaId(), TIPO_PROCESO, null, login);
        ProcesoChequera proceso = ProcesoChequera.builder()
                .lectivoId(filtro.getLectivoId())
                .facultadId(par.facultadId())
                .geograficaId(par.geograficaId())
                .claseChequeraId(filtro.getClaseChequeraId())
                .origen(filtro.getOrigen() == null ? ProcesoOrigen.ENVIO : filtro.getOrigen())
                .soloNoEnviadas(filtro.isSoloNoEnviadas())
                .codigoBarras(filtro.isCodigoBarras())
                .estado(ProcesoEstado.PENDIENTE)
                .usuarioId(usuarioId)
                .usuarioLogin(login)
                .heartbeat(ahora())
                .build();
        ProcesoChequera creado = repository.create(proceso);
        log.info("Chequeras: proceso {} creado para {}/{}/{}", creado.getProcesoId(),
                creado.getLectivoId(), creado.getFacultadId(), creado.getGeograficaId());
        return creado;
    }

    private void validar(FiltroProceso filtro) {
        if (filtro == null || filtro.getLectivoId() == null) {
            throw new ProcesoException(PROCESO_FILTRO_INCOMPLETO, "Debe indicar el lectivo");
        }
        if (filtro.getPares() == null || filtro.getPares().isEmpty()) {
            throw new ProcesoException(PROCESO_FILTRO_INCOMPLETO,
                    "Debe indicar al menos una unidad académica y sede");
        }
        if (filtro.getPares().stream().anyMatch(par -> par == null || par.facultadId() == null
                || par.geograficaId() == null)) {
            throw new ProcesoException(PROCESO_FILTRO_INCOMPLETO,
                    "Cada unidad académica y sede deben estar completas");
        }
        if (filtro.getClaseChequeraId() != null && !CLASES_ENVIABLES.contains(filtro.getClaseChequeraId())) {
            throw new ProcesoException(PROCESO_CLASE_NO_ENVIABLE,
                    "El envío masivo sólo admite las clases de chequera 2 y 5");
        }
    }

    private static List<ParAlcance> deduplicar(List<ParAlcance> pares) {
        return List.copyOf(new LinkedHashSet<>(pares));
    }

    private ProcesoChequera buscar(Long procesoId) {
        return repository.findByProcesoId(procesoId)
                .orElseThrow(() -> new ProcesoException(PROCESO_INEXISTENTE,
                        "No existe el proceso " + procesoId));
    }

    private String estadoEmision(ProcesoChequera proceso) {
        if (proceso.getJobEmisionId() == null) {
            return null;
        }
        try {
            return gateway.resumenEmision(proceso.getJobEmisionId()).estado();
        } catch (RuntimeException e) {
            return "DESCONOCIDO";
        }
    }

    private String estadoEnvio(Long jobId) {
        if (jobId == null) {
            return null;
        }
        try {
            return gateway.resumenEnvio(jobId).estado();
        } catch (RuntimeException e) {
            return "DESCONOCIDO";
        }
    }

    private void cancelarHijoEmision(ProcesoChequera proceso) {
        if (proceso.getJobEmisionId() == null) {
            return;
        }
        if (!gateway.cancelarEmision(proceso.getJobEmisionId())) {
            log.debug("Chequeras: el job de emisión {} ya estaba cerrado", proceso.getJobEmisionId());
        }
    }

    private void cancelarHijoEnvio(Long jobId) {
        if (jobId == null) {
            return;
        }
        if (!gateway.cancelarEnvio(jobId)) {
            log.debug("Chequeras: el job de envío {} ya estaba cerrado", jobId);
        }
    }

    private String login(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        try {
            return gateway.findUsuarioLogin(usuarioId).orElse(null);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static OffsetDateTime ahora() {
        return OffsetDateTime.now(ZoneOffset.UTC);
    }
}
