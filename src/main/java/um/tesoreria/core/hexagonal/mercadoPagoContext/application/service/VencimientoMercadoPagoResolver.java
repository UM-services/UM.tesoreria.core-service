package um.tesoreria.core.hexagonal.mercadoPagoContext.application.service;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ChequeraCuotaCore;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoChequeraCuota;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.VencimientoMercadoPago;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Resuelve que vencimiento/importe de la cuota corresponde publicar en Mercado Pago.
 *
 * <p>Regla vigente: mientras {@code hoy <= vencimiento1} se publica el primer vencimiento;
 * luego el segundo y finalmente el tercero. Si los tres ya pasaron devuelve el tercero (el
 * llamador decide que hacer con fechas anteriores a hoy).</p>
 */
@Component
public class VencimientoMercadoPagoResolver {

    public VencimientoMercadoPago seleccionar(ChequeraCuotaCore cuota, OffsetDateTime hoy) {
        if (hoy.isEqual(Objects.requireNonNull(cuota.vencimiento1())) || hoy.isBefore(cuota.vencimiento1())) {
            return new VencimientoMercadoPago(cuota.vencimiento1(), cuota.importe1());
        }
        if (hoy.isEqual(Objects.requireNonNull(cuota.vencimiento2())) || hoy.isBefore(cuota.vencimiento2())) {
            return new VencimientoMercadoPago(cuota.vencimiento2(), cuota.importe2());
        }
        return new VencimientoMercadoPago(cuota.vencimiento3(), cuota.importe3());
    }

    public VencimientoMercadoPago seleccionar(MercadoPagoChequeraCuota cuota, OffsetDateTime hoy) {
        if (hoy.isEqual(Objects.requireNonNull(cuota.getVencimiento1()))
                || hoy.isBefore(cuota.getVencimiento1())) {
            return new VencimientoMercadoPago(cuota.getVencimiento1(), cuota.getImporte1());
        }
        if (hoy.isEqual(Objects.requireNonNull(cuota.getVencimiento2()))
                || hoy.isBefore(cuota.getVencimiento2())) {
            return new VencimientoMercadoPago(cuota.getVencimiento2(), cuota.getImporte2());
        }
        return new VencimientoMercadoPago(cuota.getVencimiento3(), cuota.getImporte3());
    }

}
