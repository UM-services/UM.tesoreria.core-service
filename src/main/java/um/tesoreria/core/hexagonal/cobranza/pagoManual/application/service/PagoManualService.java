package um.tesoreria.core.hexagonal.cobranza.pagoManual.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.application.exception.PagoManualException;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.application.exception.PagoManualNotFoundException;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.CuotaPagoManual;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.PagoManual;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.PagoManualNuevo;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.ResultadoEliminacionPago;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.SolicitudPagoManual;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.ports.out.PagoManualGateway;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Objects;

/**
 * Alta y baja de pagos manuales.
 *
 * <p>El alta valida la cuota, el saldo y la sede, registra el pago y deja la cuota/totales
 * actualizados en la misma transacción. La baja sólo acepta pagos manuales
 * ({@code tipoPagoId = 2}) y también recalcula la cuota y los totales.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PagoManualService {

    private static final int TIPO_PAGO_MANUAL = 2;

    private final PagoManualGateway pagoManualGateway;

    @Transactional
    public PagoManual registrar(SolicitudPagoManual solicitud) {
        validarSolicitud(solicitud);
        CuotaPagoManual cuota = buscarCuota(solicitud.chequeraCuotaId());
        if (cuota.baja() != null && cuota.baja() == 1) {
            throw new PagoManualException("La cuota está de baja", true);
        }

        BigDecimal pagado = pagoManualGateway.findImportesByCuota(cuota.facultadId(),
                        cuota.tipoChequeraId(), cuota.chequeraSerieId(), cuota.productoId(),
                        cuota.alternativaId(), cuota.cuotaId()).stream()
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal importeCuota = cuota.importe1() == null ? BigDecimal.ZERO : cuota.importe1();
        BigDecimal saldo = importeCuota.subtract(pagado);
        if (saldo.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PagoManualException("La cuota ya está pagada", true);
        }
        if (solicitud.importe().compareTo(saldo) > 0) {
            throw new PagoManualException("El importe supera el saldo de la cuota ("
                    + saldo.setScale(2, RoundingMode.HALF_UP) + ")");
        }
        validarSede(cuota, solicitud.geograficaId());

        int orden = pagoManualGateway.nextOrden(cuota.facultadId(), cuota.tipoChequeraId(),
                cuota.chequeraSerieId(), cuota.productoId(), cuota.alternativaId(), cuota.cuotaId());
        PagoManual pago = pagoManualGateway.createPago(new PagoManualNuevo(
                cuota.chequeraCuotaId(),
                cuota.facultadId(),
                cuota.tipoChequeraId(),
                cuota.chequeraSerieId(),
                cuota.productoId(),
                cuota.alternativaId(),
                cuota.cuotaId(),
                orden,
                cuota.mes(),
                cuota.anho(),
                solicitud.fecha(),
                solicitud.importe().setScale(2, RoundingMode.HALF_UP),
                Objects.toString(solicitud.observaciones(), ""),
                TIPO_PAGO_MANUAL));
        pagoManualGateway.marcarPago(cuota.facultadId(), cuota.tipoChequeraId(),
                cuota.chequeraSerieId(), cuota.productoId(), cuota.alternativaId(),
                cuota.cuotaId());
        return pago;
    }

    @Transactional
    public ResultadoEliminacionPago eliminar(Long chequeraPagoId) {
        PagoManual pago = buscarPago(chequeraPagoId);
        if (!Objects.equals(pago.tipoPagoId(), TIPO_PAGO_MANUAL)) {
            throw new PagoManualException("Sólo se pueden eliminar pagos manuales", true);
        }
        pagoManualGateway.deletePago(chequeraPagoId);
        pagoManualGateway.marcarPago(pago.facultadId(), pago.tipoChequeraId(),
                pago.chequeraSerieId(), pago.productoId(), pago.alternativaId(), pago.cuotaId());
        return new ResultadoEliminacionPago(chequeraPagoId, true);
    }

    private void validarSolicitud(SolicitudPagoManual solicitud) {
        if (solicitud == null || solicitud.chequeraCuotaId() == null) {
            throw new PagoManualException("La cuota es obligatoria");
        }
        if (solicitud.importe() == null || solicitud.importe().compareTo(BigDecimal.ZERO) <= 0) {
            throw new PagoManualException("El importe debe ser mayor que cero");
        }
        if (solicitud.fecha() == null) {
            throw new PagoManualException("La fecha de pago es obligatoria");
        }
        if (solicitud.fecha().toLocalDate().isAfter(LocalDate.now(ZoneOffset.UTC))) {
            throw new PagoManualException("La fecha de pago no puede ser futura");
        }
    }

    private CuotaPagoManual buscarCuota(Long chequeraCuotaId) {
        try {
            return pagoManualGateway.findCuotaById(chequeraCuotaId)
                    .orElseThrow(() -> new PagoManualNotFoundException("No existe la cuota " + chequeraCuotaId));
        } catch (PagoManualNotFoundException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new PagoManualNotFoundException("No existe la cuota " + chequeraCuotaId);
        }
    }

    private PagoManual buscarPago(Long chequeraPagoId) {
        try {
            return pagoManualGateway.findPagoById(chequeraPagoId)
                    .orElseThrow(() -> new PagoManualNotFoundException("No existe el pago " + chequeraPagoId));
        } catch (PagoManualNotFoundException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new PagoManualNotFoundException("No existe el pago " + chequeraPagoId);
        }
    }

    private void validarSede(CuotaPagoManual cuota, Integer geograficaId) {
        if (geograficaId == null || geograficaId <= 1) {
            return;
        }
        Integer geograficaSerie = pagoManualGateway.findGeograficaIdByChequeraSerie(cuota.facultadId(),
                cuota.tipoChequeraId(), cuota.chequeraSerieId());
        if (!Objects.equals(geograficaSerie, geograficaId)) {
            throw new PagoManualException("La chequera pertenece a otra sede");
        }
    }

}
