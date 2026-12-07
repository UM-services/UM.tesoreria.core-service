package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetalle;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetalleFiltro;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetallePage;

import java.util.List;

public interface PoliticaArancelariaDetalleRepository {

    void saveAll(List<PoliticaArancelariaDetalle> detalles);

    PoliticaArancelariaDetallePage findPage(Long jobId, PoliticaArancelariaDetalleFiltro filtro);
}
