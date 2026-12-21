package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosFacturablesCandidatosUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetChequeraPagoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.FacturacionElectronicaPublicUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ComprobanteFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.DatosFiscalesFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.FacturaElectronicaRegistro;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PagoFacturable;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.PagoFacturableRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.TrabajoFacturacionRepository;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class PagoFacturableAdapter implements PagoFacturableRepository {

    private static final int TAMANO_LOTE_CONSULTA = 500;

    private final FindPagosFacturablesCandidatosUseCase findPagosFacturablesCandidatosUseCase;
    private final TrabajoFacturacionRepository trabajoFacturacionRepository;
    private final GetChequeraPagoByIdUseCase getChequeraPagoByIdUseCase;
    private final GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    private final FacturacionElectronicaPublicUseCase facturacionElectronicaPublicUseCase;

    @Override
    public List<Long> findCandidatos(OffsetDateTime desde, OffsetDateTime hasta, int tipoPagoMinimo,
                                     Long afterId, int limite) {
        int objetivo = Math.max(1, limite);
        int tamanoLote = Math.max(TAMANO_LOTE_CONSULTA, objetivo);
        List<Long> seleccionados = new ArrayList<>();
        Long cursor = afterId;
        while (seleccionados.size() < objetivo) {
            List<Long> lote = findPagosFacturablesCandidatosUseCase.findCandidatos(
                    desde, hasta, tipoPagoMinimo, cursor, tamanoLote);
            if (lote == null || lote.isEmpty()) {
                break;
            }
            Set<Long> facturados = new HashSet<>(
                    facturacionElectronicaPublicUseCase.findChequeraPagoIdsFacturados(lote));
            Set<Long> enCola = trabajoFacturacionRepository.findChequeraPagoIdsEnCola(lote);
            for (Long id : lote) {
                if (!facturados.contains(id) && !enCola.contains(id)) {
                    seleccionados.add(id);
                    if (seleccionados.size() >= objetivo) {
                        break;
                    }
                }
            }
            if (lote.size() < tamanoLote) {
                break;
            }
            Long ultimo = lote.get(lote.size() - 1);
            if (ultimo == null || (cursor != null && ultimo <= cursor)) {
                break;
            }
            cursor = ultimo;
        }
        return seleccionados;
    }

    @Override
    public Optional<PagoFacturable> findPago(Long chequeraPagoId) {
        try {
            var pago = getChequeraPagoByIdUseCase.getChequeraPagoById(chequeraPagoId).orElse(null);
            if (pago == null) {
                return Optional.empty();
            }
            var cuota = pago.getChequeraCuota();
            var serie = cuota == null ? null : cuota.getChequeraSerie();
            var persona = serie == null ? null : serie.getPersona();
            if (cuota == null || serie == null || persona == null) {
                return Optional.empty();
            }
            Long chequeraId = cuota.getChequeraId() != null ? cuota.getChequeraId() : serie.getChequeraId();
            return Optional.of(PagoFacturable.builder()
                    .chequeraPagoId(pago.getChequeraPagoId())
                    .chequeraId(chequeraId)
                    .facultadId(pago.getFacultadId())
                    .tipoChequeraId(pago.getTipoChequeraId())
                    .chequeraSerieId(pago.getChequeraSerieId())
                    .productoId(pago.getProductoId())
                    .alternativaId(pago.getAlternativaId())
                    .cuotaId(pago.getCuotaId())
                    .personaId(serie.getPersonaId())
                    .personaApellido(persona.getApellido())
                    .personaNombre(persona.getNombre())
                    .importe(pago.getImporte())
                    .fecha(pago.getFecha())
                    .tipoPagoId(pago.getTipoPagoId())
                    .build());
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<DatosFiscalesFacturacion> findDatosFiscales(Long chequeraId) {
        if (chequeraId == null) {
            return Optional.empty();
        }
        return facturacionElectronicaPublicUseCase.findDelegacionByChequeraId(chequeraId)
                .map(delegacion -> DatosFiscalesFacturacion.builder()
                        .cuit(valor(delegacion.getCuit()))
                        .razonSocial(valor(delegacion.getRazonSocial()))
                        .domicilio(valor(delegacion.getDomicilio()))
                        .email(valor(delegacion.getEmail()))
                        .condicionIva(valor(delegacion.getCondicionIva()))
                        .build());
    }

    @Override
    public Optional<ComprobanteFacturacion> findComprobante(Integer comprobanteId) {
        try {
            return getComprobanteByIdUseCase.getComprobanteById(comprobanteId)
                    .map(comprobante -> ComprobanteFacturacion.builder()
                            .comprobanteId(comprobante.getComprobanteId())
                            .descripcion(valor(comprobante.getDescripcion()))
                            .facturacionElectronica(comprobante.getFacturacionElectronica() == null
                                    ? (byte) 0 : comprobante.getFacturacionElectronica())
                            .comprobanteAfipId(comprobante.getComprobanteAfipId())
                            .puntoVenta(comprobante.getPuntoVenta())
                            .build());
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean existeFactura(Long chequeraPagoId) {
        return facturacionElectronicaPublicUseCase.existsByChequeraPagoId(chequeraPagoId);
    }

    @Override
    public Optional<Long> findFacturaId(Long chequeraPagoId) {
        return facturacionElectronicaPublicUseCase.findFacturacionElectronicaIdByChequeraPagoId(chequeraPagoId);
    }

    @Override
    public Optional<Long> findUltimoNumeroComprobante(Integer comprobanteId) {
        return facturacionElectronicaPublicUseCase.findUltimoNumeroComprobante(comprobanteId);
    }

    @Override
    public FacturaElectronicaRegistro guardarFactura(FacturaElectronicaRegistro registro) {
        var saved = facturacionElectronicaPublicUseCase.addFacturacion(
                new FacturacionElectronicaPublicUseCase.FacturacionElectronicaSolicitud(
                        registro.getChequeraPagoId(), registro.getComprobanteId(),
                        registro.getNumeroComprobante(), registro.getPersonaId(),
                        registro.getTipoDocumento(), registro.getApellido(), registro.getNombre(),
                        registro.getCuit(), registro.getCondicionIva(), registro.getImporte(),
                        registro.getCae(), registro.getFechaRecibo(), registro.getFechaVencimientoCae()));
        return FacturaElectronicaRegistro.builder()
                .facturacionElectronicaId(saved.getFacturacionElectronicaId())
                .chequeraPagoId(saved.getChequeraPagoId())
                .comprobanteId(saved.getComprobanteId())
                .numeroComprobante(saved.getNumeroComprobante())
                .personaId(saved.getPersonaId())
                .tipoDocumento(saved.getTipoDocumento())
                .apellido(saved.getApellido())
                .nombre(saved.getNombre())
                .cuit(saved.getCuit())
                .condicionIva(saved.getCondicionIva())
                .importe(saved.getImporte())
                .cae(saved.getCae())
                .fechaRecibo(saved.getFechaRecibo())
                .fechaVencimientoCae(saved.getFechaVencimientoCae())
                .build();
    }

    private String valor(String value) {
        return value == null ? "" : value;
    }
}
