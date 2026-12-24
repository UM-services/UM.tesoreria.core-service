package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

/** Operaciones de contexto de Mercado Pago que necesita la P.A. automática. */
public interface ActualizarContextosMercadoPagoPoliticaUseCase {

    /** Marca {@code changed = 1} en los contextos activos de las cuotas indicadas y devuelve las cuotas con contexto. */
    Set<Long> marcarActivosPendientes(List<Long> chequeraCuotaIds);

    /** Crea contextos activos pendientes para las cuotas que no tenían uno. */
    void guardarPendientes(List<Solicitud> solicitudes);

    record Solicitud(Long chequeraCuotaId, OffsetDateTime fechaVencimiento, BigDecimal importe) {
    }
}
