package um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.model.PlantillaArancel;

import java.util.List;

public interface PlantillaArancelUseCase {
    List<PlantillaArancel> findAllByPlantilla(Integer facultadId, Integer lectivoId, Integer tipoChequeraId,
                                              Integer arancelTipoId);
}
