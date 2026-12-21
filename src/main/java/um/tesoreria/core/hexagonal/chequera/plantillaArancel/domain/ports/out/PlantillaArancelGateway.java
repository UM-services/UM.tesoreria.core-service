package um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.model.PlantillaCuotaSource;

import java.math.BigDecimal;
import java.util.List;

public interface PlantillaArancelGateway {
    List<PlantillaCuotaSource> findCuotas(Integer facultadId, Integer lectivoId, Integer tipoChequeraId);
    BigDecimal findPorcentaje(Integer arancelTipoId, Integer productoId);
}
