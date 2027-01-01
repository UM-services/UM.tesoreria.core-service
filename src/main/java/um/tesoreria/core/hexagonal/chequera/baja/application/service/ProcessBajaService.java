package um.tesoreria.core.hexagonal.chequera.baja.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaProceso;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.ChequeraSerieBajaData;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.CuotaProcesoBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.ProcessBajaUseCase;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.ProcessBajaGateway;
import um.tesoreria.core.util.Periodo;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProcessBajaService implements ProcessBajaUseCase {

    private static final int CUTOFF_DAY = 15;
    private static final int MAX_MONTH = 12;
    private static final int DEFAULT_MONTH = 3;
    private static final byte BAJA_ACTIVE = 1;
    private static final byte BAJA_INACTIVE = 0;

    private final ProcessBajaGateway gateway;

    @Override
    @Transactional
    public Boolean undoBaja(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        validateInputParameters(facultadId, tipoChequeraId, chequeraSerieId);
        List<CuotaProcesoBaja> cuotas = gateway.findCuotasByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        cuotas.forEach(this::processCuotaUndo);
        return true;
    }

    @Override
    @Transactional
    public Boolean makeBaja(BajaProceso baja) {
        if (baja == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Baja object cannot be null");
        }
        if (baja.getFecha() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Baja fecha cannot be null");
        }
        validateInputParameters(baja.getFacultadId(), baja.getTipoChequeraId(), baja.getChequeraSerieId());
        if (baja.getEgresado() == null) {
            baja.setEgresado((byte) 0);
        }
        log.debug("Processing makeBaja for facultadId: {}, tipoChequeraId: {}, chequeraSerieId: {}",
                baja.getFacultadId(), baja.getTipoChequeraId(), baja.getChequeraSerieId());

        ChequeraSerieBajaData chequeraSerie = gateway.findChequeraSerie(baja.getFacultadId(),
                        baja.getTipoChequeraId(), baja.getChequeraSerieId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Cannot find ChequeraSerie " + baja.getFacultadId() + "." + baja.getTipoChequeraId()
                                + "." + baja.getChequeraSerieId()));

        baja.setBajaId(gateway.findBajaIdByUnique(baja.getFacultadId(), baja.getTipoChequeraId(),
                baja.getChequeraSerieId()).orElse(null));
        gateway.saveBaja(baja);
        log.debug("Baja -> {}", baja);

        undoBaja(baja.getFacultadId(), baja.getTipoChequeraId(), baja.getChequeraSerieId());

        Periodo periodo = calculatePeriodo(baja);
        processPendingCuotas(baja, periodo, chequeraSerie.alternativaId());
        return true;
    }

    private void validateInputParameters(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        if (facultadId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "FacultadId cannot be null");
        }
        if (tipoChequeraId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "TipoChequeraId cannot be null");
        }
        if (chequeraSerieId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ChequeraSerieId cannot be null");
        }
    }

    private void processCuotaUndo(CuotaProcesoBaja cuota) {
        gateway.updateCuotaBaja(cuota.chequeraCuotaId(), BAJA_INACTIVE);
        processDebitosUndo(cuota);
    }

    private void processDebitosUndo(CuotaProcesoBaja cuota) {
        List<Long> debitoIds = gateway.findDebitoIdsAsociados(cuota.facultadId(), cuota.tipoChequeraId(),
                cuota.chequeraSerieId(), cuota.productoId(), cuota.alternativaId(), cuota.cuotaId());
        debitoIds.forEach(debitoId -> gateway.updateDebitoFechaBaja(debitoId, null));
    }

    private Periodo calculatePeriodo(BajaProceso baja) {
        Periodo periodo = Periodo.builder()
                .anho(baja.getFecha().getYear())
                .mes(baja.getFecha().getMonthValue())
                .build();
        if (baja.getFecha().getDayOfMonth() > CUTOFF_DAY) {
            periodo.next();
        }
        return periodo;
    }

    private void processPendingCuotas(BajaProceso baja, Periodo periodo, Integer alternativaId) {
        List<CuotaProcesoBaja> pendingCuotas = gateway.findPendientesBaja(baja.getFacultadId(),
                baja.getTipoChequeraId(), baja.getChequeraSerieId(), alternativaId);
        pendingCuotas.forEach(cuota -> processPendingCuota(cuota, periodo, baja));
    }

    private void processPendingCuota(CuotaProcesoBaja cuota, Periodo periodo, BajaProceso baja) {
        int mes = normalizeMonth(cuota.mes() == null ? 0 : cuota.mes());
        if (shouldProcessCuota(periodo, cuota.anho() == null ? 0 : cuota.anho(), mes)) {
            gateway.updateCuotaBaja(cuota.chequeraCuotaId(), BAJA_ACTIVE);
            processDebitosBaja(cuota, baja);
        }
    }

    private int normalizeMonth(int mes) {
        return mes > MAX_MONTH ? DEFAULT_MONTH : mes;
    }

    private boolean shouldProcessCuota(Periodo periodo, int cuotaAnho, int cuotaMes) {
        return periodo.getAnho() * 100 + periodo.getMes() <= cuotaAnho * 100 + cuotaMes;
    }

    private void processDebitosBaja(CuotaProcesoBaja cuota, BajaProceso baja) {
        List<Long> debitoIds = gateway.findDebitoIdsAsociados(cuota.facultadId(), cuota.tipoChequeraId(),
                cuota.chequeraSerieId(), cuota.productoId(), cuota.alternativaId(), cuota.cuotaId());
        debitoIds.forEach(debitoId -> gateway.updateDebitoFechaBaja(debitoId, baja.getFecha()));
    }
}
