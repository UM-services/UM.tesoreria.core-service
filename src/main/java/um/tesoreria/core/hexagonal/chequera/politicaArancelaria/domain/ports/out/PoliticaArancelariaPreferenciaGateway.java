package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaConsistencia;

/** Verificación/actualización de la preferencia de Mercado Pago de una cuota. */
public interface PoliticaArancelariaPreferenciaGateway {

    PoliticaArancelariaConsistencia verificar(Long chequeraCuotaId, boolean dryRun);
}
