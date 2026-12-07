package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetalleFiltro;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetallePage;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaFiltro;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJob;

import java.util.List;

/** Contrato de la corrida masiva de P.A. */
public interface PoliticaArancelariaMasivaUseCase {

    PoliticaArancelariaJob iniciar(PoliticaArancelariaFiltro filtro, Long usuarioId, String usuarioLogin);

    /** Disparo del cron: resuelve el lectivo corriente y evita duplicar una corrida real del día. */
    void iniciarProgramada();

    PoliticaArancelariaJob consultar(Long jobId);

    PoliticaArancelariaJob cancelar(Long jobId);

    PoliticaArancelariaDetallePage detalle(Long jobId, PoliticaArancelariaDetalleFiltro filtro);

    List<PoliticaArancelariaJob> pendientes();

    Integer lectivoCorriente();
}
