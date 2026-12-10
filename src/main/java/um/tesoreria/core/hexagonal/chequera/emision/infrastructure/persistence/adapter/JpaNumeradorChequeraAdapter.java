package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.persistence.adapter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionTemplate;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.emision.application.exception.EmisionException;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.NumeradorChequeraPort;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;
import um.tesoreria.core.model.ChequeraSerieControl;
import um.tesoreria.core.repository.ChequeraSerieControlRepository;

import java.util.Objects;

/**
 * Numeración de chequeras equivalente a {@code clsDAOCheqSerie.numChequera}
 * ({@code clsDAOCheqSerie.cls:1960}).
 *
 * <p>El legacy tomaba el máximo de {@code chequera_serie_control} por facultad y tipo,
 * verificaba que el número no estuviera usado y registraba el control. Acá se agrega un
 * bloqueo pesimista sobre la última fila de control; si la tabla todavía no tiene filas para ese
 * par, o el legacy reserva en paralelo sin tomar ese lock, la unique constraint sigue siendo la
 * última defensa y la reserva se reintenta con el siguiente número.</p>
 *
 * <p><b>Por qué {@code REQUIRES_NEW}:</b> una violación de constraint deja la transacción del
 * llamador en rollback-only, así que el reintento no puede hacerse dentro de la misma
 * transacción. La reserva se confirma en una transacción propia; si la emisión falla después de
 * reservar, el número queda quemado (hueco), igual que ocurre en el circuito legacy.</p>
 *
 * <p><b>Columnas {@code csc_*_nueva}:</b> en la base son {@code NOT NULL DEFAULT 0}; el alta
 * legacy las registra en 0 y esta reserva debe hacer lo mismo. Pasar {@code null} (como se hacía
 * antes) hace fallar todo alta con error 1048, que se confundía con un conflicto de numeración.</p>
 */
@Component
@Slf4j
public class JpaNumeradorChequeraAdapter implements NumeradorChequeraPort {

    /** Intentos de reserva antes de informar el conflicto de numeración. */
    static final int MAX_INTENTOS = 5;

    private final ChequeraSerieControlRepository controlRepository;
    private final ChequeraSerieService chequeraSerieService;
    private final TransactionOperations reservaPropia;

    @Autowired
    public JpaNumeradorChequeraAdapter(ChequeraSerieControlRepository controlRepository,
                                       ChequeraSerieService chequeraSerieService,
                                       PlatformTransactionManager transactionManager) {
        this(controlRepository, chequeraSerieService, nuevaTransaccion(transactionManager));
    }

    JpaNumeradorChequeraAdapter(ChequeraSerieControlRepository controlRepository,
                                ChequeraSerieService chequeraSerieService,
                                TransactionOperations reservaPropia) {
        this.controlRepository = controlRepository;
        this.chequeraSerieService = chequeraSerieService;
        this.reservaPropia = reservaPropia;
    }

    @Override
    public Long siguienteNumero(Integer facultadId, Integer tipoChequeraId) {
        Long ultimoCandidato = null;
        for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
            try {
                return reservaPropia.execute(status -> reservar(facultadId, tipoChequeraId));
            } catch (NumeroOcupadoException e) {
                ultimoCandidato = e.getCandidato();
                log.warn("Número de chequera {}.{}.{} ocupado; intento {}/{}", facultadId, tipoChequeraId,
                        e.getCandidato(), intento, MAX_INTENTOS);
            }
        }
        log.error("No se pudo reservar el número de chequera para {}.{} tras {} intentos",
                facultadId, tipoChequeraId, MAX_INTENTOS);
        String numero = ultimoCandidato == null ? "" : " " + ultimoCandidato;
        throw new EmisionException(ReglasEmision.CONFLICTO_NUMERACION,
                "No se pudo reservar el número de chequera" + numero + "; reintente la emisión");
    }

    private Long reservar(Integer facultadId, Integer tipoChequeraId) {
        Long base = controlRepository
                .findFirstByFacultadIdAndTipoChequeraIdOrderByChequeraSerieIdDesc(facultadId, tipoChequeraId)
                .map(ChequeraSerieControl::getChequeraSerieId)
                .orElse(0L);
        Long candidato = base + 1;
        int intentos = 0;
        while (existeNumero(facultadId, tipoChequeraId, candidato) && intentos++ < 10000) {
            candidato++;
        }
        try {
            controlRepository.saveAndFlush(new ChequeraSerieControl(null, facultadId, tipoChequeraId, candidato,
                    (byte) 0, 0, 0, 0L, (byte) 0));
            return candidato;
        } catch (DuplicateKeyException e) {
            throw new NumeroOcupadoException(candidato, e);
        } catch (DataIntegrityViolationException e) {
            // Cualquier otra violación es un defecto de mapa/datos, no una carrera de numeración:
            // no debe disfrazarse de CONFLICTO_NUMERACION (así se ocultó el 1048 de los null).
            log.error("Error inesperado al reservar el número {}.{}.{}", facultadId, tipoChequeraId, candidato, e);
            throw new IllegalStateException(
                    "No se pudo registrar la reserva del número de chequera " + candidato, e);
        }
    }

    private boolean existeNumero(Integer facultadId, Integer tipoChequeraId, Long numero) {
        boolean enSerie = chequeraSerieService.findAllByNumber(facultadId, numero).stream()
                .anyMatch(serie -> Objects.equals(serie.getTipoChequeraId(), tipoChequeraId));
        boolean enControl = controlRepository
                .findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, numero)
                .isPresent();
        return enSerie || enControl;
    }

    private static TransactionOperations nuevaTransaccion(PlatformTransactionManager transactionManager) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return template;
    }

    /** Número tomado por otra transacción entre la lectura y el insert (clave única). */
    private static final class NumeroOcupadoException extends RuntimeException {

        private final Long candidato;

        private NumeroOcupadoException(Long candidato, Throwable causa) {
            super("Número de chequera " + candidato + " ocupado", causa);
            this.candidato = candidato;
        }

        private Long getCandidato() {
            return candidato;
        }
    }
}
