package um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllByChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.FindAllTotalByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionAlternativaData;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCuotaData;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionSerieData;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionTotalData;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionTrackingGateway;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ChequeraImpresionTrackingGatewayAdapter implements ChequeraImpresionTrackingGateway {

    private final GetChequeraSerieByIdUseCase getChequeraSerieByIdUseCase;
    private final FindAllByChequeraAlternativaUseCase findAllByChequeraAlternativaUseCase;
    private final FindAllTotalByChequeraUseCase findAllTotalByChequeraUseCase;
    private final GetChequeraAlternativaByChequeraUseCase getChequeraAlternativaByChequeraUseCase;

    @Override
    public ChequeraImpresionSerieData findSerieByChequeraId(Long chequeraId) {
        var serie = getChequeraSerieByIdUseCase.getById(chequeraId)
                .orElseThrow(() -> new IllegalStateException("Cannot find ChequeraSerie " + chequeraId));
        return ChequeraImpresionSerieData.builder()
                .facultadId(serie.getFacultadId())
                .tipoChequeraId(serie.getTipoChequeraId())
                .chequeraSerieId(serie.getChequeraSerieId())
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .lectivoId(serie.getLectivoId())
                .geograficaId(serie.getGeograficaId())
                .arancelTipoId(serie.getArancelTipoId())
                .alternativaId(serie.getAlternativaId())
                .usuarioId(serie.getUsuarioId())
                .version(serie.getVersion())
                .hpum(serie.getHpum())
                .becaPorcentaje(serie.getBecaPorcentaje())
                .becaResolucion(serie.getBecaResolucion())
                .becaFecha(serie.getBecaFecha())
                .becaUserId(serie.getBecaUserId())
                .build();
    }

    @Override
    public List<ChequeraImpresionCuotaData> findCuotas(Integer facultadId, Integer tipoChequeraId,
                                                       Long chequeraSerieId, Integer alternativaId) {
        return findAllByChequeraAlternativaUseCase
                .findAllByChequeraAlternativa(facultadId, tipoChequeraId, chequeraSerieId, alternativaId).stream()
                .map(cuota -> ChequeraImpresionCuotaData.builder()
                        .facultadId(cuota.getFacultadId())
                        .tipoChequeraId(cuota.getTipoChequeraId())
                        .chequeraSerieId(cuota.getChequeraSerieId())
                        .productoId(cuota.getProductoId())
                        .alternativaId(cuota.getAlternativaId())
                        .cuotaId(cuota.getCuotaId())
                        .mes(cuota.getMes())
                        .anho(cuota.getAnho())
                        .arancelTipoId(cuota.getArancelTipoId())
                        .vencimiento1(cuota.getVencimiento1())
                        .importe1(cuota.getImporte1())
                        .vencimiento2(cuota.getVencimiento2())
                        .importe2(cuota.getImporte2())
                        .vencimiento3(cuota.getVencimiento3())
                        .importe3(cuota.getImporte3())
                        .build())
                .toList();
    }

    @Override
    public List<ChequeraImpresionTotalData> findTotales(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId) {
        return findAllTotalByChequeraUseCase.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(total -> new ChequeraImpresionTotalData(total.getProductoId(), total.getTotal()))
                .toList();
    }

    @Override
    public List<ChequeraImpresionAlternativaData> findAlternativas(Integer facultadId, Integer tipoChequeraId,
                                                                    Long chequeraSerieId, Integer alternativaId) {
        return getChequeraAlternativaByChequeraUseCase
                .getChequeraAlternativaByChequera(facultadId, tipoChequeraId, chequeraSerieId, alternativaId).stream()
                .map(alternativa -> new ChequeraImpresionAlternativaData(alternativa.getProductoId(),
                        alternativa.getTitulo(), alternativa.getCuotas()))
                .toList();
    }

}
