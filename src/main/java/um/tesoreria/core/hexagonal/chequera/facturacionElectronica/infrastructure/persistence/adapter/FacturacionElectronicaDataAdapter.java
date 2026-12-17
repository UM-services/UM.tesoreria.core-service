package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.exception.FacturacionElectronicaException;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.exception.ChequeraPagoException;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.PagoFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out.EnvioFacturacionRepository;
import um.tesoreria.core.model.FacturacionElectronica;
import um.tesoreria.core.service.FacturacionElectronicaService;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Adaptador de lectura sobre los servicios de chequera, pagos y facturación electrónica.
 * Acoplamiento controlado con slices/legacy existentes (decisión D2 del plan).
 */
@Component
@RequiredArgsConstructor
public class FacturacionElectronicaDataAdapter implements FacturacionElectronicaDataPort {

    private final ChequeraSerieService chequeraSerieService;
    private final ChequeraPagoService chequeraPagoService;
    private final FacturacionElectronicaService facturacionElectronicaService;
    private final EnvioFacturacionRepository envioFacturacionRepository;

    @Override
    public Optional<DatosChequera> findChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        try {
            ChequeraSerie serie = chequeraSerieService.findByUnique(facultadId, tipoChequeraId, chequeraSerieId);
            return Optional.of(DatosChequera.builder()
                    .chequeraId(serie.getChequeraId())
                    .facultadId(serie.getFacultadId())
                    .tipoChequeraId(serie.getTipoChequeraId())
                    .chequeraSerieId(serie.getChequeraSerieId())
                    .geograficaId(serie.getGeograficaId())
                    .build());
        } catch (ChequeraSerieException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<PagoFacturacionElectronica> findPagos(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId) {
        List<ChequeraPago> pagos = chequeraPagoService.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        if (pagos == null) {
            return List.of();
        }
        return pagos.stream().map(this::toPago).toList();
    }

    @Override
    public List<ReciboFacturacionElectronica> findRecibosByPagoIds(List<Long> chequeraPagoIds) {
        if (chequeraPagoIds == null || chequeraPagoIds.isEmpty()) {
            return List.of();
        }
        List<FacturacionElectronica> recibos = facturacionElectronicaService.findAllByChequeraPagoIds(chequeraPagoIds);
        if (recibos == null) {
            return List.of();
        }
        List<Long> reciboIds = recibos.stream()
                .map(FacturacionElectronica::getFacturacionElectronicaId)
                .filter(Objects::nonNull)
                .toList();
        Map<Long, EnvioFacturacion> envios = envioFacturacionRepository
                .findByFacturacionElectronicaIds(reciboIds).stream()
                .collect(Collectors.toMap(EnvioFacturacion::getFacturacionElectronicaId,
                        Function.identity(), (a, b) -> a));
        return recibos.stream()
                .map(recibo -> toRecibo(recibo, envios.get(recibo.getFacturacionElectronicaId())))
                .toList();
    }

    @Override
    public Optional<DatosChequera> findChequeraDeRecibo(Long facturacionElectronicaId) {
        FacturacionElectronica recibo;
        try {
            recibo = facturacionElectronicaService.findByFacturacionElectronicaId(facturacionElectronicaId);
        } catch (FacturacionElectronicaException e) {
            return Optional.empty();
        }
        Integer facultadId = null;
        Integer tipoChequeraId = null;
        Long chequeraSerieId = null;
        if (recibo.getChequeraPago() != null) {
            facultadId = recibo.getChequeraPago().getFacultadId();
            tipoChequeraId = recibo.getChequeraPago().getTipoChequeraId();
            chequeraSerieId = recibo.getChequeraPago().getChequeraSerieId();
        }
        if (facultadId == null || tipoChequeraId == null || chequeraSerieId == null) {
            try {
                ChequeraPago pago = chequeraPagoService.findByChequeraPagoId(recibo.getChequeraPagoId());
                facultadId = pago.getFacultadId();
                tipoChequeraId = pago.getTipoChequeraId();
                chequeraSerieId = pago.getChequeraSerieId();
            } catch (ChequeraPagoException e) {
                return Optional.empty();
            }
        }
        return findChequera(facultadId, tipoChequeraId, chequeraSerieId);
    }

    private PagoFacturacionElectronica toPago(ChequeraPago pago) {
        return PagoFacturacionElectronica.builder()
                .chequeraPagoId(pago.getChequeraPagoId())
                .alternativaId(pago.getAlternativaId())
                .fecha(pago.getFecha())
                .importe(pago.getImporte())
                .idMercadoPago(pago.getIdMercadoPago())
                .productoNombre(pago.getProducto() == null ? "" : valor(pago.getProducto().getNombre()))
                .tipoPagoNombre(pago.getTipoPago() == null ? "" : valor(pago.getTipoPago().getNombre()))
                .cuotaMes(pago.getChequeraCuota() == null ? null : pago.getChequeraCuota().getMes())
                .cuotaAnho(pago.getChequeraCuota() == null ? null : pago.getChequeraCuota().getAnho())
                .cuotaVencimiento1(pago.getChequeraCuota() == null ? null : pago.getChequeraCuota().getVencimiento1())
                .cuotaImporte1(pago.getChequeraCuota() == null ? null : pago.getChequeraCuota().getImporte1())
                .build();
    }

    private ReciboFacturacionElectronica toRecibo(FacturacionElectronica recibo, EnvioFacturacion envio) {
        var comprobante = recibo.getComprobante();
        EstadoEnvioFacturacion estadoEnvio = envio == null || envio.getEstado() == null
                ? EstadoEnvioFacturacion.PENDIENTE
                : envio.getEstado();
        return ReciboFacturacionElectronica.builder()
                .facturacionElectronicaId(recibo.getFacturacionElectronicaId())
                .chequeraPagoId(recibo.getChequeraPagoId())
                .comprobanteId(recibo.getComprobanteId())
                .numeroComprobante(recibo.getNumeroComprobante())
                .comprobanteDescripcion(comprobante == null ? "" : valor(comprobante.getDescripcion()))
                .comprobantePuntoVenta(comprobante == null ? null : comprobante.getPuntoVenta())
                .apellido(valor(recibo.getApellido()))
                .nombre(valor(recibo.getNombre()))
                .cuit(valor(recibo.getCuit()))
                .condicionIva(valor(recibo.getCondicionIva()))
                .importe(recibo.getImporte())
                .cae(valor(recibo.getCae()))
                .fechaRecibo(recibo.getFechaRecibo())
                .fechaVencimientoCae(recibo.getFechaVencimientoCae())
                .estadoEnvio(estadoEnvio)
                .intentosEnvio(envio == null ? 0 : envio.getIntentos())
                .proximoIntentoEnvio(envio == null ? null : envio.getProximoIntento())
                .enviadoAt(envio == null ? null : envio.getEnviadoAt())
                .errorEnvioCodigo(envio == null ? null : envio.getErrorCodigo())
                .errorEnvioMensaje(envio == null ? null : envio.getErrorMensaje())
                .actualizadoEnvio(envio == null ? null : envio.getUpdated())
                .build();
    }

    private String valor(String value) {
        return value == null ? "" : value;
    }
}
