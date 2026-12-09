package um.tesoreria.core.hexagonal.mercadoPagoContext.application.service;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.VencimientoMercadoPago;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Regla pura de consistencia entre el contexto de Mercado Pago y el par vencimiento/importe que
 * corresponde publicar para la cuota (el que resuelve {@code VencimientoMercadoPagoResolver}).
 *
 * <p>Un contexto con {@code changed = 1} se considera inconsistente aunque los valores coincidan:
 * la marca indica que la preferencia quedó pendiente de actualizar en una corrida anterior.</p>
 */
@Component
public class ConsistenciaCuotaContextoPolicy {

    private static final byte PENDIENTE = 1;

    /** El destino se puede publicar solo si tiene importe positivo y su fecha no quedó en el pasado. */
    public boolean destinoVigente(VencimientoMercadoPago destino, OffsetDateTime hoy) {
        return destino != null
                && destino.fechaVencimiento() != null
                && destino.importe() != null
                && destino.importe().signum() > 0
                && !destino.fechaVencimiento().isBefore(hoy);
    }

    public boolean esConsistente(MercadoPagoContext contexto, VencimientoMercadoPago destino) {
        if (contexto == null || destino == null) {
            return false;
        }
        if (Byte.valueOf(PENDIENTE).equals(contexto.getChanged())) {
            return false;
        }
        return mismaFecha(contexto.getFechaVencimiento(), destino.fechaVencimiento())
                && mismoImporte(contexto.getImporte(), destino.importe());
    }

    /** Compara por instante: el mismo momento con distinto offset es la misma fecha. */
    private boolean mismaFecha(OffsetDateTime a, OffsetDateTime b) {
        return a != null && b != null && a.isEqual(b);
    }

    /** Compara sin importar la escala (100 vs 100.0000). */
    private boolean mismoImporte(BigDecimal a, BigDecimal b) {
        return a != null && b != null && a.compareTo(b) == 0;
    }

}
