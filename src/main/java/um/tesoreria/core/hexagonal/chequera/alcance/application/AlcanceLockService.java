package um.tesoreria.core.hexagonal.chequera.alcance.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.model.AlcanceChequera;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.model.AlcanceLock;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.ports.out.AlcanceLockRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

/**
 * Exclusión por alcance (lectivo + facultad + sede) de todo el circuito de chequeras.
 *
 * <p>Regla: un proceso combinado y los jobs de generación o envío de un mismo alcance no pueden
 * correr a la vez; alcances distintos sí. El proceso combinado conserva el bloqueo durante sus
 * tres fases y los jobs hijos no lo liberan.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AlcanceLockService {

    private final AlcanceLockRepository repository;

    public Optional<AlcanceLock> ocupado(AlcanceChequera alcance) {
        return repository.findByAlcance(alcance);
    }

    /**
     * Toma el bloqueo. Si el alcance ya está ocupado propaga la violación de unicidad; el caso de
     * uso que llama la traduce a un 409 con su propio código.
     */
    @Transactional
    public void tomar(AlcanceChequera alcance, String tipo, Long refId, String usuarioLogin) {
        repository.crear(AlcanceLock.builder()
                .lectivoId(alcance.lectivoId())
                .facultadId(alcance.facultadId())
                .geograficaId(alcance.geograficaId())
                .tipo(tipo)
                .refId(refId)
                .usuarioLogin(usuarioLogin)
                .created(OffsetDateTime.now(ZoneOffset.UTC))
                .build());
    }

    /**
     * Libera el bloqueo si lo posee un job (no un proceso combinado). Lo usan los servicios de
     * job al completar, cancelar o fallar.
     */
    @Transactional
    public void liberarSiCorresponde(AlcanceChequera alcance) {
        if (!alcance.completo()) {
            return;
        }
        repository.findByAlcance(alcance)
                .filter(lock -> !AlcanceLock.TIPO_PROCESO.equals(lock.getTipo()))
                .ifPresent(lock -> {
                    repository.eliminar(alcance);
                    log.debug("Chequeras: se liberó el alcance {}/{}/{} (job {})",
                            alcance.lectivoId(), alcance.facultadId(), alcance.geograficaId(), lock.getTipo());
                });
    }

    /** Libera el bloqueo sin importar el tipo: sólo lo usa el proceso combinado al terminar. */
    @Transactional
    public void liberar(AlcanceChequera alcance) {
        if (!alcance.completo()) {
            return;
        }
        repository.eliminar(alcance);
    }

    public List<AlcanceLock> todos() {
        return repository.findAll();
    }
}
