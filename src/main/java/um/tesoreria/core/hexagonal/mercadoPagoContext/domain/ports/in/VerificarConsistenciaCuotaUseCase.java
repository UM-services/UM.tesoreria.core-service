package um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in;

import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ConsistenciaContexto;

/**
 * Verifica que el contexto de Mercado Pago de una cuota coincida con el par
 * vencimiento/importe que corresponde publicar y, si no coincide, actualiza la preferencia
 * conservando el mismo {@code init_point}.
 */
public interface VerificarConsistenciaCuotaUseCase {

    /**
     * Verifica y, si corresponde, actualiza la preferencia existente. Nunca crea una preferencia
     * ni un contexto (comportamiento del endpoint manual).
     */
    default ConsistenciaContexto verificar(Long chequeraCuotaId, boolean dryRun) {
        return verificar(chequeraCuotaId, dryRun, false);
    }

    /**
     * @param crearSiFalta si es {@code true} y la cuota no tiene preferencia (o contexto), la crea.
     *                     Lo usa el barrido diario; el endpoint manual lo deja en {@code false}.
     */
    ConsistenciaContexto verificar(Long chequeraCuotaId, boolean dryRun, boolean crearSiFalta);

}
