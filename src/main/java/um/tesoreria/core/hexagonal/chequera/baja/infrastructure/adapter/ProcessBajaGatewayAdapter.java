package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaProceso;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.ChequeraSerieBajaData;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.CuotaProcesoBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.ProcessBajaGateway;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.entity.BajaEntity;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.repository.JpaBajaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.ProcesoBajaChequeraCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.ProcesoBajaDebitoUseCase;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProcessBajaGatewayAdapter implements ProcessBajaGateway {

    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final ProcesoBajaChequeraCuotaUseCase cuotaUseCase;
    private final ProcesoBajaDebitoUseCase debitoUseCase;
    private final JpaBajaRepository bajaRepository;

    @Override
    public Optional<ChequeraSerieBajaData> findChequeraSerie(Integer facultadId, Integer tipoChequeraId,
                                                             Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> new ChequeraSerieBajaData(serie.getAlternativaId()));
    }

    @Override
    public List<CuotaProcesoBaja> findCuotasByChequera(Integer facultadId, Integer tipoChequeraId,
                                                       Long chequeraSerieId) {
        return cuotaUseCase.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(cuota -> new CuotaProcesoBaja(cuota.getChequeraCuotaId(), cuota.getFacultadId(),
                        cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                        cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho()))
                .toList();
    }

    @Override
    public List<CuotaProcesoBaja> findPendientesBaja(Integer facultadId, Integer tipoChequeraId,
                                                     Long chequeraSerieId, Integer alternativaId) {
        return cuotaUseCase.findAllPendientesBaja(facultadId, tipoChequeraId, chequeraSerieId, alternativaId)
                .stream()
                .map(cuota -> new CuotaProcesoBaja(cuota.getChequeraCuotaId(), cuota.getFacultadId(),
                        cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                        cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho()))
                .toList();
    }

    @Override
    public void updateCuotaBaja(Long chequeraCuotaId, byte baja) {
        cuotaUseCase.updateBaja(chequeraCuotaId, baja);
    }

    @Override
    public List<Long> findDebitoIdsAsociados(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                             Integer productoId, Integer alternativaId, Integer cuotaId) {
        return debitoUseCase.findAllAsociados(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                alternativaId, cuotaId).stream().map(debito -> debito.getDebitoId()).toList();
    }

    @Override
    public void updateDebitoFechaBaja(Long debitoId, OffsetDateTime fechaBaja) {
        debitoUseCase.updateFechaBaja(debitoId, fechaBaja);
    }

    @Override
    public Optional<Long> findBajaIdByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return bajaRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId).map(BajaEntity::getBajaId);
    }

    @Override
    public void saveBaja(BajaProceso baja) {
        BajaEntity entity = BajaEntity.builder()
                .bajaId(baja.getBajaId())
                .facultadId(baja.getFacultadId()).tipoChequeraId(baja.getTipoChequeraId())
                .chequeraSerieId(baja.getChequeraSerieId()).chequeraId(baja.getChequeraId())
                .lectivoId(baja.getLectivoId()).personaId(baja.getPersonaId())
                .documentoId(baja.getDocumentoId()).fecha(baja.getFecha())
                .observaciones(baja.getObservaciones()).egresado(baja.getEgresado()).build();
        bajaRepository.save(entity);
    }
}
