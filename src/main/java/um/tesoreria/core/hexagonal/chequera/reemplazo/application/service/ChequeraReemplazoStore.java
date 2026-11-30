package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.application.service.ChequeraTotalService;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.model.ChequeraTotal;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraReemplazoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraAlternativaReemplazoEntity;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.repository.JpaChequeraAlternativaReemplazoRepository;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.persistence.entity.ReemplazoTotalEntity;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.persistence.repository.JpaReemplazoTotalRepository;
import um.tesoreria.core.kotlin.model.ChequeraAlternativa;
import um.tesoreria.core.kotlin.model.ChequeraCuotaReemplazo;
import um.tesoreria.core.kotlin.model.ChequeraSerieReemplazo;
import um.tesoreria.core.kotlin.repository.ChequeraCuotaReemplazoRepository;
import um.tesoreria.core.kotlin.repository.ChequeraSerieReemplazoRepository;
import um.tesoreria.core.model.ChequeraPagoReemplazo;
import um.tesoreria.core.repository.ChequeraPagoReemplazoRepository;
import um.tesoreria.core.service.ChequeraAlternativaService;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Movimiento de filas entre las tablas reales y las tablas {@code *_reemplazo}.
 *
 * <p>Se apoya en las entidades JPA legacy de las tablas de reemplazo para no declarar
 * segundos mapeos (Hibernate rechaza dos entidades sobre la misma tabla).</p>
 */
@Component
@RequiredArgsConstructor
public class ChequeraReemplazoStore {

    private final ChequeraSerieReemplazoRepository serieReemplazoRepository;
    private final ChequeraCuotaReemplazoRepository cuotaReemplazoRepository;
    private final ChequeraPagoReemplazoRepository pagoReemplazoRepository;
    private final JpaReemplazoTotalRepository totalReemplazoRepository;
    private final JpaChequeraAlternativaReemplazoRepository alternativaReemplazoRepository;
    private final ChequeraSerieService chequeraSerieService;
    private final ChequeraTotalService chequeraTotalService;
    private final ChequeraAlternativaService chequeraAlternativaService;
    private final ChequeraCuotaService chequeraCuotaService;
    private final ChequeraPagoService chequeraPagoService;

    public Optional<ChequeraSerieReemplazo> findSerieReemplazo(Integer facultadId, Integer tipoChequeraId,
                                                               Long chequeraSerieId) {
        Optional<ChequeraSerieReemplazo> encontrada = serieReemplazoRepository
                .findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
        return encontrada == null ? Optional.empty() : encontrada;
    }

    public ChequeraSerieReemplazo findSerieReemplazoById(Long chequeraReemplazoId) {
        return serieReemplazoRepository.findById(chequeraReemplazoId)
                .orElseThrow(() -> new ChequeraReemplazoException(chequeraReemplazoId));
    }

    public List<ChequeraSerieReemplazo> findReemplazadas(BigDecimal personaId, Integer documentoId,
                                                         Integer lectivoId) {
        return serieReemplazoRepository.findAllByPersonaIdAndDocumentoIdAndLectivoId(personaId, documentoId,
                lectivoId);
    }

    /**
     * Copia la chequera real a las tablas de reemplazo. La serie se guarda primero
     * para que las FKs de cuotas/totales/alternativas encuentren su fila.
     */
    public void copiar(ChequeraSerie serie) {
        serieReemplazoRepository.save(toSerieReemplazo(serie));

        for (ChequeraTotal total : chequeraTotalService.findAllByChequera(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId())) {
            totalReemplazoRepository.save(ReemplazoTotalEntity.builder()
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
            alternativaReemplazoRepository.save(ChequeraAlternativaReemplazoEntity.builder()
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
            cuotaReemplazoRepository.save(toCuotaReemplazo(cuota));
        }

        for (ChequeraPago pago : chequeraPagoService.findAllByChequera(serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId())) {
            pagoReemplazoRepository.save(toPagoReemplazo(pago));
        }
    }

    /**
     * Restaura la chequera desde las tablas de reemplazo a las tablas reales y borra
     * las filas de reemplazo. La serie se guarda primero para obtener el nuevo
     * {@code chequeraId} que referencian las cuotas.
     */
    public void restaurar(ChequeraSerieReemplazo reemplazo) {
        Integer facultadId = reemplazo.getFacultadId();
        Integer tipoChequeraId = reemplazo.getTipoChequeraId();
        Long chequeraSerieId = reemplazo.getChequeraSerieId();

        ChequeraSerie serie = chequeraSerieService.add(toSerieReal(reemplazo));
        Long chequeraId = serie.getChequeraId();

        List<ChequeraTotal> totales = totalReemplazoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId)
                .stream()
                .map(this::toTotalReal)
                .toList();
        if (!totales.isEmpty()) {
            chequeraTotalService.saveAll(totales);
        }

        List<ChequeraAlternativa> alternativas = alternativaReemplazoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId)
                .stream()
                .map(this::toAlternativaReal)
                .toList();
        if (!alternativas.isEmpty()) {
            chequeraAlternativaService.saveAll(alternativas);
        }

        List<ChequeraCuota> cuotas = cuotaReemplazoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId)
                .stream()
                .filter(java.util.Objects::nonNull)
                .map(cuota -> toCuotaReal(cuota, chequeraId))
                .toList();
        if (!cuotas.isEmpty()) {
            chequeraCuotaService.saveAll(cuotas);
        }

        pagoReemplazoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId)
                .forEach(pago -> chequeraPagoService.create(toPagoReal(pago)));

        borrarReemplazo(facultadId, tipoChequeraId, chequeraSerieId);
    }

    public void borrarReemplazo(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        pagoReemplazoRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
        cuotaReemplazoRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
        alternativaReemplazoRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId,
                tipoChequeraId, chequeraSerieId);
        totalReemplazoRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
        serieReemplazoRepository.deleteByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    private ChequeraSerieReemplazo toSerieReemplazo(ChequeraSerie serie) {
        ChequeraSerieReemplazo reemplazo = new ChequeraSerieReemplazo();
        reemplazo.setFacultadId(serie.getFacultadId());
        reemplazo.setTipoChequeraId(serie.getTipoChequeraId());
        reemplazo.setChequeraSerieId(serie.getChequeraSerieId());
        reemplazo.setPersonaId(serie.getPersonaId());
        reemplazo.setDocumentoId(serie.getDocumentoId());
        reemplazo.setLectivoId(serie.getLectivoId());
        reemplazo.setArancelTipoId(serie.getArancelTipoId() == null ? null : serie.getArancelTipoId().longValue());
        reemplazo.setCursoId(serie.getCursoId());
        reemplazo.setAsentado(serie.getAsentado() == null ? 0 : serie.getAsentado().intValue());
        reemplazo.setGeograficaId(serie.getGeograficaId());
        reemplazo.setFecha(serie.getFecha() == null ? OffsetDateTime.now() : serie.getFecha());
        reemplazo.setCuotasPagadas(serie.getCuotasPagadas() == null ? 0 : serie.getCuotasPagadas());
        reemplazo.setObservaciones(nvl(serie.getObservaciones()));
        reemplazo.setAlternativaId(serie.getAlternativaId());
        reemplazo.setAlgoPagado(serie.getAlgoPagado() == null ? (byte) 0 : serie.getAlgoPagado());
        reemplazo.setTipoImpresionId(serie.getTipoImpresionId());
        reemplazo.setUsuarioId(serie.getUsuarioId());
        return reemplazo;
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
        ChequeraCuotaReemplazo reemplazo = new ChequeraCuotaReemplazo();
        reemplazo.setFacultadId(cuota.getFacultadId());
        reemplazo.setTipoChequeraId(cuota.getTipoChequeraId());
        reemplazo.setChequeraSerieId(cuota.getChequeraSerieId());
        reemplazo.setProductoId(cuota.getProductoId());
        reemplazo.setAlternativaId(cuota.getAlternativaId());
        reemplazo.setCuotaId(cuota.getCuotaId());
        reemplazo.setMes(nvl(cuota.getMes()));
        reemplazo.setAnho(nvl(cuota.getAnho()));
        reemplazo.setArancelTipoId(cuota.getArancelTipoId());
        reemplazo.setVencimiento1(cuota.getVencimiento1());
        reemplazo.setImporte1(nvl(cuota.getImporte1()));
        reemplazo.setImporte1Original(nvl(cuota.getImporte1Original()));
        reemplazo.setVencimiento2(cuota.getVencimiento2());
        reemplazo.setImporte2(nvl(cuota.getImporte2()));
        reemplazo.setImporte2Original(nvl(cuota.getImporte2Original()));
        reemplazo.setVencimiento3(cuota.getVencimiento3());
        reemplazo.setImporte3(nvl(cuota.getImporte3()));
        reemplazo.setImporte3Original(nvl(cuota.getImporte3Original()));
        reemplazo.setCodigoBarras(nvl(cuota.getCodigoBarras()));
        reemplazo.setI2Of5(nvl(cuota.getI2Of5()));
        reemplazo.setPagado(nvl(cuota.getPagado()));
        reemplazo.setBaja(nvl(cuota.getBaja()));
        reemplazo.setManual(nvl(cuota.getManual()));
        reemplazo.setCompensada(nvl(cuota.getCompensada()));
        reemplazo.setTramoId(cuota.getTramoId());
        return reemplazo;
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

    private ChequeraTotal toTotalReal(ReemplazoTotalEntity total) {
        return ChequeraTotal.builder()
                .facultadId(total.getFacultadId())
                .tipoChequeraId(total.getTipoChequeraId())
                .chequeraSerieId(total.getChequeraSerieId())
                .productoId(total.getProductoId())
                .total(total.getTotal())
                .pagado(total.getPagado())
                .build();
    }

    private ChequeraAlternativa toAlternativaReal(ChequeraAlternativaReemplazoEntity alternativa) {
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

    private static BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    private static Integer nvl(Integer value) {
        return value == null ? 0 : value;
    }

    private static Byte nvl(Byte value) {
        return value == null ? (byte) 0 : value;
    }

}
