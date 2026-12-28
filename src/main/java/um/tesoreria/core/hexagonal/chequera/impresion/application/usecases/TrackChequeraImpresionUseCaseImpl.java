package um.tesoreria.core.hexagonal.chequera.impresion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.impresion.application.service.ChequeraImpresionCabeceraService;
import um.tesoreria.core.hexagonal.chequera.impresion.application.service.ChequeraImpresionDetalleService;
import um.tesoreria.core.hexagonal.chequera.impresion.application.service.ChequeraImpresionProperties;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionAlternativaData;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionSerieData;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionTotalData;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.TrackChequeraImpresionUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionTrackingGateway;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.service.ChequeraImpresionSnapshotComparator;
import um.tesoreria.core.util.Tool;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TrackChequeraImpresionUseCaseImpl implements TrackChequeraImpresionUseCase {

    private final ChequeraImpresionTrackingGateway gateway;
    private final ChequeraImpresionCabeceraService chequeraImpresionCabeceraService;
    private final ChequeraImpresionDetalleService chequeraImpresionDetalleService;
    private final ChequeraImpresionProperties chequeraImpresionProperties;

    @Override
    @Transactional
    public void track(Long chequeraId) {
        ChequeraImpresionSerieData serie = gateway.findSerieByChequeraId(chequeraId);
        ChequeraImpresionCabecera cabecera = new ChequeraImpresionCabecera(null, serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId(), Tool.hourAbsoluteArgentina(),
                serie.getPersonaId(), serie.getDocumentoId(), serie.getLectivoId(), serie.getGeograficaId(),
                serie.getArancelTipoId(), serie.getAlternativaId(), serie.getUsuarioId(), serie.getVersion(),
                serie.getHpum() == null ? 0 : serie.getHpum(), serie.getBecaPorcentaje(), serie.getBecaResolucion(),
                serie.getBecaFecha(), serie.getBecaUserId());
        Map<Integer, ChequeraImpresionTotalData> totales = gateway
                .findTotales(serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId())
                .stream().collect(Collectors.toMap(ChequeraImpresionTotalData::getProductoId, total -> total));
        Map<Integer, ChequeraImpresionAlternativaData> alternativas = gateway
                .findAlternativas(serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId(),
                        serie.getAlternativaId())
                .stream().collect(Collectors.toMap(ChequeraImpresionAlternativaData::getProductoId,
                        alternativa -> alternativa));
        List<ChequeraImpresionDetalle> detalles = new ArrayList<>();
        for (var cuota : gateway.findCuotas(serie.getFacultadId(), serie.getTipoChequeraId(),
                serie.getChequeraSerieId(), serie.getAlternativaId())) {
            ChequeraImpresionTotalData total = totales.get(cuota.getProductoId());
            ChequeraImpresionAlternativaData alternativa = alternativas.get(cuota.getProductoId());
            detalles.add(new ChequeraImpresionDetalle(null, null,
                    cuota.getFacultadId(), cuota.getTipoChequeraId(), cuota.getChequeraSerieId(),
                    cuota.getProductoId(), cuota.getAlternativaId(), cuota.getCuotaId(), alternativa.getTitulo(),
                    total.getTotal(), alternativa.getCuotas(), cuota.getMes(), cuota.getAnho(),
                    cuota.getArancelTipoId(), cuota.getVencimiento1(), cuota.getImporte1(),
                    cuota.getVencimiento2(), cuota.getImporte2(), cuota.getVencimiento3(), cuota.getImporte3(),
                    serie.getUsuarioId(), serie.getVersion()));
        }

        // Un reprint con el mismo contenido no debe crear otra cabecera + N detalles.
        var ultimo = chequeraImpresionCabeceraService.findLastByUnique(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId());
        if (ultimo.isPresent()) {
            var ultimosDetalles = chequeraImpresionDetalleService.findAllByCabeceraId(
                    ultimo.get().getChequeraImpresionCabeceraId());
            if (ChequeraImpresionSnapshotComparator.sameSnapshot(ultimo.get(), ultimosDetalles, cabecera, detalles)) {
                chequeraImpresionCabeceraService.touch(ultimo.get(), Tool.hourAbsoluteArgentina());
                return;
            }
        }

        cabecera = chequeraImpresionCabeceraService.add(cabecera);
        Long cabeceraId = cabecera.getChequeraImpresionCabeceraId();
        detalles.forEach(detalle -> detalle.setChequeraImpresionCabeceraId(cabeceraId));
        chequeraImpresionDetalleService.saveAll(detalles);
        purgeOldSnapshots(serie);
    }

    private void purgeOldSnapshots(ChequeraImpresionSerieData serie) {
        int maxHistory = chequeraImpresionProperties.getMaxHistory();
        if (maxHistory <= 0) {
            return;
        }
        List<ChequeraImpresionCabecera> snapshots = chequeraImpresionCabeceraService.findAllByChequera(
                serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId());
        if (snapshots.size() <= maxHistory) {
            return;
        }
        List<Long> obsoletos = snapshots.subList(maxHistory, snapshots.size()).stream()
                .map(ChequeraImpresionCabecera::getChequeraImpresionCabeceraId)
                .toList();
        chequeraImpresionDetalleService.deleteAllByCabeceraIds(obsoletos);
        chequeraImpresionCabeceraService.deleteAllByIds(obsoletos);
    }

}
