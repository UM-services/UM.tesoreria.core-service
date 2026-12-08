package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaPersonaResultado;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ConsistenciaContexto;

import java.util.List;

/**
 * Resultado del endpoint manual de P.A.: lo que hizo la política arancelaria y el estado de las
 * preferencias de Mercado Pago de las cuotas afectadas.
 *
 * <p>{@code preferenciasOmitidasPorTiempo} son cuotas no procesadas por haberse agotado el
 * presupuesto de tiempo; no se incluyen en {@code preferencias}.</p>
 */
public record PoliticaArancelariaPersonaCompleta(PoliticaArancelariaPersonaResultado resultado,
                                                 List<ConsistenciaContexto> preferencias,
                                                 int preferenciasOmitidasPorTiempo) {
}
