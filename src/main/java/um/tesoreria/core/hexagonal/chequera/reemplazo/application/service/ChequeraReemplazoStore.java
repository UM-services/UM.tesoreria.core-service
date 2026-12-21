package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.service.ChequeraAlternativaService;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.application.service.ChequeraTotalService;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.model.ChequeraTotal;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraReemplazoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.*;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraReemplazoStore {

    private final ChequeraReemplazoRepository reemplazoRepository;
    private final ChequeraSerieService chequeraSerieService;
    private final ChequeraTotalService chequeraTotalService;
    private final ChequeraAlternativaService chequeraAlternativaService;
    private final ChequeraCuotaService chequeraCuotaService;
    private final ChequeraPagoService chequeraPagoService;

    public Optional<ChequeraSerieReemplazo> findSerieReemplazo(Integer facultadId, Integer tipoChequeraId,
                                                               Long chequeraSerieId) {
        return reemplazoRepository.findSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId);
    }

    public ChequeraSerieReemplazo findSerieReemplazoById(Long chequeraReemplazoId) {
        return reemplazoRepository.findSerieById(chequeraReemplazoId)
                .orElseThrow(() -> new ChequeraReemplazoException(chequeraReemplazoId));
    }

    public List<ChequeraSerieReemplazo> findReemplazadas(BigDecimal personaId, Integer documentoId,
                                                         Integer lectivoId) {
        return reemplazoRepository.findSeriesByPersonaIdAndDocumentoIdAndLectivoId(personaId, documentoId, lectivoId);
    }

    public void copiar(ChequeraSerie serie) {
        reemplazoRepository.saveSerie(toSerieReemplazo(serie));

        for (ChequeraTotal total : chequeraTotalService.findAllByChequera(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId())) {
            reemplazoRepository.saveTotal(ChequeraTotalReemplazo.builder()
                    .facultadId(total.getFacultadId())
                    .tipoChequeraId(total.getTipoChequeraId())
                    .chequeraSerieId(total.getChequeraSerieId())
                    .productoId(total.getProductoId())
                    .total(nvl(total.getTotal()))
                    .pagado(nvl(total.getPagado()))
                    .build());
        }

        for (ChequeraAlternativa alternativa : chequeraAlternativaService.findAllByChequera(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId())) {
            reemplazoRepository.saveAlternativa(ChequeraAlternativaReemplazo.builder()
                    .facultadId(alternativa.getFacultadId())
                    .tipoChequeraId(alternativa.getTipoChequeraId())
                    .chequeraSerieId(alternativa.getChequeraSerieId())
                    .productoId(alternativa.getProductoId())
                    .alternativaId(alternativa.getAlternativaId())
                    .titulo(nvl(alternativa.getTitulo()))
                    .cuotas(alternativa.getCuotas())
                    .build());
        }

        for (ChequeraCuota cuota : chequeraCuotaService.findAllByChequera(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId())) {
            reemplazoRepository.saveCuota(toCuotaReemplazo(cuota));
        }

        for (ChequeraPago pago : chequeraPagoService.findAllByChequera(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId())) {
            reemplazoRepository.savePago(toPagoReemplazo(pago));
        }
    }

    public void restaurar(ChequeraSerieReemplazo reemplazo) {
        Integer facultadId = reemplazo.getFacultadId();
        Integer tipoChequeraId = reemplazo.getTipoChequeraId();
        Long chequeraSerieId = reemplazo.getChequeraSerieId();

        ChequeraSerie serie = chequeraSerieService.add(toSerieReal(reemplazo));
        Long chequeraId = serie.getChequeraId();

        List<ChequeraTotal> totales = reemplazoRepository
                .findTotalesByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(this::toTotalReal).toList();
        if (!totales.isEmpty()) {
            chequeraTotalService.saveAll(totales);
        }

        List<ChequeraAlternativa> alternativas = reemplazoRepository
                .findAlternativasByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(this::toAlternativaReal).toList();
        if (!alternativas.isEmpty()) {
            chequeraAlternativaService.saveAll(alternativas);
        }

        List<ChequeraCuota> cuotas = reemplazoRepository
                .findCuotasByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .filter(java.util.Objects::nonNull)
                .map(cuota -> toCuotaReal(cuota, chequeraId)).toList();
        if (!cuotas.isEmpty()) {
            chequeraCuotaService.saveAll(cuotas);
        }

        reemplazoRepository.findPagosByChequera(facultadId, tipoChequeraId, chequeraSerieId)
                .forEach(pago -> chequeraPagoService.create(toPagoReal(pago)));

        borrarReemplazo(facultadId, tipoChequeraId, chequeraSerieId);
    }

    public void borrarReemplazo(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        reemplazoRepository.deletePagosByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        reemplazoRepository.deleteCuotasByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        reemplazoRepository.deleteAlternativasByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        reemplazoRepository.deleteTotalesByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        reemplazoRepository.deleteSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId);
    }

    private ChequeraSerieReemplazo toSerieReemplazo(ChequeraSerie serie) {
        return ChequeraSerieReemplazo.builder()
                .facultadId(serie.getFacultadId())
                .tipoChequeraId(serie.getTipoChequeraId())
                .chequeraSerieId(serie.getChequeraSerieId())
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .lectivoId(serie.getLectivoId())
                .arancelTipoId(serie.getArancelTipoId() == null ? null : serie.getArancelTipoId().longValue())
                .cursoId(serie.getCursoId())
                .asentado(serie.getAsentado() == null ? 0 : serie.getAsentado().intValue())
                .geograficaId(serie.getGeograficaId())
                .fecha(serie.getFecha() == null ? OffsetDateTime.now() : serie.getFecha())
                .cuotasPagadas(serie.getCuotasPagadas() == null ? 0 : serie.getCuotasPagadas())
                .observaciones(nvl(serie.getObservaciones()))
                .alternativaId(serie.getAlternativaId())
                .algoPagado(serie.getAlgoPagado() == null ? (byte) 0 : serie.getAlgoPagado())
                .tipoImpresionId(serie.getTipoImpresionId())
                .usuarioId(serie.getUsuarioId())
                .build();
    }

    private ChequeraSerie toSerieReal(ChequeraSerieReemplazo reemplazo) {
        return ChequeraSerie.builder()
                .facultadId(reemplazo.getFacultadId())
                .tipoChequeraId(reemplazo.getTipoChequeraId())
                .chequeraSerieId(reemplazo.getChequeraSerieId())
                .personaId(reemplazo.getPersonaId())
                .documentoId(reemplazo.getDocumentoId())
                .lectivoId(reemplazo.getLectivoId())
                .arancelTipoId(reemplazo.getArancelTipoId() == null ? null : reemplazo.getArancelTipoId().intValue())
                .cursoId(reemplazo.getCursoId())
                .asentado((byte) reemplazo.getAsentado())
                .geograficaId(reemplazo.getGeograficaId())
                .fecha(reemplazo.getFecha())
                .cuotasPagadas(reemplazo.getCuotasPagadas())
                .observaciones(reemplazo.getObservaciones())
                .alternativaId(reemplazo.getAlternativaId())
                .algoPagado(reemplazo.getAlgoPagado())
                .tipoImpresionId(reemplazo.getTipoImpresionId())
                .usuarioId(reemplazo.getUsuarioId())
                .build();
    }

    private ChequeraCuotaReemplazo toCuotaReemplazo(ChequeraCuota cuota) {
        return ChequeraCuotaReemplazo.builder()
                .facultadId(cuota.getFacultadId())
                .tipoChequeraId(cuota.getTipoChequeraId())
                .chequeraSerieId(cuota.getChequeraSerieId())
                .productoId(cuota.getProductoId())
                .alternativaId(cuota.getAlternativaId())
                .cuotaId(cuota.getCuotaId())
                .mes(nvl(cuota.getMes()))
                .anho(nvl(cuota.getAnho()))
                .arancelTipoId(cuota.getArancelTipoId())
                .vencimiento1(cuota.getVencimiento1())
                .importe1(nvl(cuota.getImporte1()))
                .importe1Original(nvl(cuota.getImporte1Original()))
                .vencimiento2(cuota.getVencimiento2())
                .importe2(nvl(cuota.getImporte2()))
                .importe2Original(nvl(cuota.getImporte2Original()))
                .vencimiento3(cuota.getVencimiento3())
                .importe3(nvl(cuota.getImporte3()))
                .importe3Original(nvl(cuota.getImporte3Original()))
                .codigoBarras(nvl(cuota.getCodigoBarras()))
                .i2Of5(nvl(cuota.getI2Of5()))
                .pagado(nvl(cuota.getPagado()))
                .baja(nvl(cuota.getBaja()))
                .manual(nvl(cuota.getManual()))
                .compensada(nvl(cuota.getCompensada()))
                .tramoId(cuota.getTramoId())
                .build();
    }

    private ChequeraCuota toCuotaReal(ChequeraCuotaReemplazo reemplazo, Long chequeraId) {
        return ChequeraCuota.builder()
                .chequeraId(chequeraId)
                .facultadId(reemplazo.getFacultadId())
                .tipoChequeraId(reemplazo.getTipoChequeraId())
                .chequeraSerieId(reemplazo.getChequeraSerieId())
                .productoId(reemplazo.getProductoId())
                .alternativaId(reemplazo.getAlternativaId())
                .cuotaId(reemplazo.getCuotaId())
                .mes(reemplazo.getMes())
                .anho(reemplazo.getAnho())
                .arancelTipoId(reemplazo.getArancelTipoId())
                .vencimiento1(reemplazo.getVencimiento1())
                .importe1(reemplazo.getImporte1())
                .importe1Original(reemplazo.getImporte1Original())
                .vencimiento2(reemplazo.getVencimiento2())
                .importe2(reemplazo.getImporte2())
                .importe2Original(reemplazo.getImporte2Original())
                .vencimiento3(reemplazo.getVencimiento3())
                .importe3(reemplazo.getImporte3())
                .importe3Original(reemplazo.getImporte3Original())
                .codigoBarras(reemplazo.getCodigoBarras())
                .i2Of5(reemplazo.getI2Of5())
                .pagado(reemplazo.getPagado())
                .baja(reemplazo.getBaja())
                .manual(reemplazo.getManual())
                .compensada(reemplazo.getCompensada())
                .tramoId(reemplazo.getTramoId())
                .build();
    }

    private ChequeraPagoReemplazo toPagoReemplazo(ChequeraPago pago) {
        return ChequeraPagoReemplazo.builder()
                .facultadId(pago.getFacultadId())
                .tipoChequeraId(pago.getTipoChequeraId())
                .chequeraSerieId(pago.getChequeraSerieId())
                .productoId(pago.getProductoId())
                .alternativaId(pago.getAlternativaId())
                .cuotaId(pago.getCuotaId())
                .orden(nvl(pago.getOrden()))
                .mes(nvl(pago.getMes()))
                .anho(nvl(pago.getAnho()))
                .fecha(pago.getFecha())
                .acreditacion(pago.getAcreditacion())
                .importe(nvl(pago.getImporte()))
                .path(nvl(pago.getPath()))
                .archivo(nvl(pago.getArchivo()))
                .observaciones(nvl(pago.getObservaciones()))
                .archivoBancoId(pago.getArchivoBancoId())
                .archivoBancoIdAcreditacion(pago.getArchivoBancoIdAcreditacion())
                .verificador(nvl(pago.getVerificador()))
                .tipoPagoId(pago.getTipoPagoId())
                .build();
    }

    private ChequeraPago toPagoReal(ChequeraPagoReemplazo pago) {
        return ChequeraPago.builder()
                .facultadId(pago.getFacultadId())
                .tipoChequeraId(pago.getTipoChequeraId())
                .chequeraSerieId(pago.getChequeraSerieId())
                .productoId(pago.getProductoId())
                .alternativaId(pago.getAlternativaId())
                .cuotaId(pago.getCuotaId())
                .orden(pago.getOrden())
                .mes(pago.getMes())
                .anho(pago.getAnho())
                .fecha(pago.getFecha())
                .acreditacion(pago.getAcreditacion())
                .importe(pago.getImporte())
                .path(pago.getPath())
                .archivo(pago.getArchivo())
                .observaciones(pago.getObservaciones())
                .archivoBancoId(pago.getArchivoBancoId())
                .archivoBancoIdAcreditacion(pago.getArchivoBancoIdAcreditacion())
                .verificador(pago.getVerificador())
                .tipoPagoId(pago.getTipoPagoId())
                .build();
    }

    private ChequeraTotal toTotalReal(ChequeraTotalReemplazo total) {
        return ChequeraTotal.builder()
                .facultadId(total.getFacultadId())
                .tipoChequeraId(total.getTipoChequeraId())
                .chequeraSerieId(total.getChequeraSerieId())
                .productoId(total.getProductoId())
                .total(total.getTotal())
                .pagado(total.getPagado())
                .build();
    }

    private ChequeraAlternativa toAlternativaReal(ChequeraAlternativaReemplazo alternativa) {
        ChequeraAlternativa resultado = new ChequeraAlternativa();
        resultado.setFacultadId(alternativa.getFacultadId());
        resultado.setTipoChequeraId(alternativa.getTipoChequeraId());
        resultado.setChequeraSerieId(alternativa.getChequeraSerieId());
        resultado.setProductoId(alternativa.getProductoId());
        resultado.setAlternativaId(alternativa.getAlternativaId());
        resultado.setTitulo(nvl(alternativa.getTitulo()));
        resultado.setCuotas(alternativa.getCuotas());
        return resultado;
    }

    private static BigDecimal nvl(BigDecimal value) { return value == null ? BigDecimal.ZERO : value; }
    private static String nvl(String value) { return value == null ? "" : value; }
    private static Integer nvl(Integer value) { return value == null ? 0 : value; }
    private static Byte nvl(Byte value) { return value == null ? (byte) 0 : value; }
}
