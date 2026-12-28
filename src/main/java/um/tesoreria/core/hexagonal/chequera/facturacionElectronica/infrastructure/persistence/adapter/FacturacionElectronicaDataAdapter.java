package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetChequeraPagoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service.FacturacionElectronicaService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.FacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.PagoFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.in.EnvioFacturacionConsultaUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Adaptador de lectura sobre los puertos públicos de chequera, pagos, comprobante y envío.
 */
@Component
@RequiredArgsConstructor
public class FacturacionElectronicaDataAdapter implements FacturacionElectronicaDataPort {

    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final FindPagosByChequeraUseCase findPagosByChequeraUseCase;
    private final FacturacionElectronicaService facturacionElectronicaService;
    private final EnvioFacturacionConsultaUseCase envioFacturacionConsultaUseCase;
    private final GetChequeraPagoByIdUseCase getChequeraPagoByIdUseCase;
    private final GetComprobanteByIdUseCase getComprobanteByIdUseCase;

    @Override
    public Optional<DatosChequera> findChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> DatosChequera.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .geograficaId(serie.getGeograficaId())
                        .build());
    }

    @Override
    public List<PagoFacturacionElectronica> findPagos(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId) {
        var pagos = findPagosByChequeraUseCase.findPagosByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        if (pagos == null) {
            return List.of();
        }
        return pagos.stream().map(pago -> {
            var cuota = pago.getChequeraCuota();
            return PagoFacturacionElectronica.builder()
                    .chequeraPagoId(pago.getChequeraPagoId())
                    .alternativaId(pago.getAlternativaId())
                    .fecha(pago.getFecha())
                    .importe(pago.getImporte())
                    .idMercadoPago(pago.getIdMercadoPago())
                    .productoNombre(pago.getProducto() == null ? "" : valor(pago.getProducto().getNombre()))
                    .tipoPagoNombre(pago.getTipoPago() == null ? "" : valor(pago.getTipoPago().getNombre()))
                    .cuotaMes(cuota == null ? null : cuota.getMes())
                    .cuotaAnho(cuota == null ? null : cuota.getAnho())
                    .cuotaVencimiento1(cuota == null ? null : cuota.getVencimiento1())
                    .cuotaImporte1(cuota == null ? null : cuota.getImporte1())
                    .build();
        }).toList();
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
        Map<Long, EnvioReciboData> envios = envioFacturacionConsultaUseCase
                .findByFacturacionElectronicaIds(reciboIds).stream()
                .map(envio -> new EnvioReciboData(
                        envio.getFacturacionElectronicaId(),
                        envio.getEstado() == null ? null
                                : EstadoEnvioFacturacion.valueOf(envio.getEstado().name()),
                        envio.getIntentos(),
                        envio.getProximoIntento(),
                        envio.getEnviadoAt(),
                        envio.getErrorCodigo(),
                        envio.getErrorMensaje(),
                        envio.getUpdated()))
                .collect(Collectors.toMap(EnvioReciboData::facturacionElectronicaId,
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
        return getChequeraPagoByIdUseCase.getChequeraPagoById(recibo.getChequeraPagoId())
                .flatMap(pago -> findChequera(pago.getFacultadId(), pago.getTipoChequeraId(),
                        pago.getChequeraSerieId()));
    }

    private ReciboFacturacionElectronica toRecibo(FacturacionElectronica recibo, EnvioReciboData envio) {
        var comprobante = recibo.getComprobanteId() == null ? null
                : getComprobanteByIdUseCase.getComprobanteById(recibo.getComprobanteId()).orElse(null);
        EstadoEnvioFacturacion estadoEnvio = envio == null || envio.estado() == null
                ? EstadoEnvioFacturacion.PENDIENTE
                : envio.estado();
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
                .intentosEnvio(envio == null ? 0 : envio.intentos())
                .proximoIntentoEnvio(envio == null ? null : envio.proximoIntento())
                .enviadoAt(envio == null ? null : envio.enviadoAt())
                .errorEnvioCodigo(envio == null ? null : envio.errorCodigo())
                .errorEnvioMensaje(envio == null ? null : envio.errorMensaje())
                .actualizadoEnvio(envio == null ? null : envio.actualizado())
                .build();
    }

    private String valor(String value) {
        return value == null ? "" : value;
    }

    private record EnvioReciboData(
            Long facturacionElectronicaId,
            EstadoEnvioFacturacion estado,
            Integer intentos,
            OffsetDateTime proximoIntento,
            OffsetDateTime enviadoAt,
            String errorCodigo,
            String errorMensaje,
            OffsetDateTime actualizado) {
    }
}
