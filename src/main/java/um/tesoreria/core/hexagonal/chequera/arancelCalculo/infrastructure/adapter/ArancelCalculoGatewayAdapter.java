package um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ChequeraSerieArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.FacultadArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.GuaraniUbicacionArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.LectivoArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.TipoChequeraArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.ports.out.ArancelCalculoGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.guarani.guaraniUbicacion.domain.ports.in.GetAllGuaraniUbicacionesUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ArancelCalculoGatewayAdapter implements ArancelCalculoGateway {

    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final GetAllGuaraniUbicacionesUseCase getAllGuaraniUbicacionesUseCase;

    @Override
    public Optional<ChequeraSerieArancel> findSerieByUnique(Integer facultadId, Integer tipoChequeraId,
                                                            Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> new ChequeraSerieArancel(
                        serie.getFacultadId(),
                        serie.getTipoChequeraId(),
                        serie.getChequeraSerieId(),
                        serie.getPersonaId(),
                        serie.getLectivoId(),
                        serie.getGeograficaId()));
    }

    @Override
    public Optional<TipoChequeraArancel> findTipoChequera(Integer tipoChequeraId) {
        return getTipoChequeraByIdUseCase.getTipoChequeraById(tipoChequeraId)
                .map(tipo -> new TipoChequeraArancel(
                        tipo.getTipoChequeraId(),
                        tipo.getClaseChequera() == null ? null : tipo.getClaseChequera().getGrado()));
    }

    @Override
    public Optional<FacultadArancel> findFacultad(Integer facultadId) {
        return getFacultadByIdUseCase.getById(facultadId)
                .map(facultad -> new FacultadArancel(facultad.getFacultadId(),
                        facultad.getGuaraniResponsableAcademica()));
    }

    @Override
    public Optional<LectivoArancel> findLectivo(Integer lectivoId) {
        return getLectivoByIdUseCase.getLectivoById(lectivoId)
                .map(lectivo -> new LectivoArancel(lectivo.getLectivoId(), lectivo.getFechaInicio()));
    }

    @Override
    public List<GuaraniUbicacionArancel> findAllGuaraniUbicaciones() {
        return getAllGuaraniUbicacionesUseCase.getAll().stream()
                .map(ubicacion -> new GuaraniUbicacionArancel(ubicacion.getUbicacion(),
                        ubicacion.getGeograficaId()))
                .toList();
    }
}
