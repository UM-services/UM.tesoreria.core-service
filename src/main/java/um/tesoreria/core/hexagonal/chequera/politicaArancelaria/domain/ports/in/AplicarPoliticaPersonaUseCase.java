package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaPersonaResultado;

import java.math.BigDecimal;

/** Aplica P.A. a todas las cuotas vencidas de una persona. */
public interface AplicarPoliticaPersonaUseCase {

    PoliticaArancelariaPersonaResultado procesar(BigDecimal personaId, Integer documentoId,
                                                  PoliticaArancelariaContexto contexto);
}
