package um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ChequeraSerieArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.FacultadArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.GuaraniUbicacionArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.LectivoArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.TipoChequeraArancel;

import java.util.List;
import java.util.Optional;

public interface ArancelCalculoGateway {
    Optional<ChequeraSerieArancel> findSerieByUnique(Integer facultadId, Integer tipoChequeraId,
                                                     Long chequeraSerieId);

    Optional<TipoChequeraArancel> findTipoChequera(Integer tipoChequeraId);

    Optional<FacultadArancel> findFacultad(Integer facultadId);

    Optional<LectivoArancel> findLectivo(Integer lectivoId);

    List<GuaraniUbicacionArancel> findAllGuaraniUbicaciones();
}
