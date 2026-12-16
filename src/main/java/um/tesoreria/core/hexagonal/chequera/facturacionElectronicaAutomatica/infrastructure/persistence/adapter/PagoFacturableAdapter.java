package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ComprobanteFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.DatosFiscalesFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.FacturaElectronicaRegistro;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PagoFacturable;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.PagoFacturableRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.repository.PagoFacturableCriteriaRepository;
import um.tesoreria.core.hexagonal.comprobante.application.service.ComprobanteService;
import um.tesoreria.core.hexagonal.comprobante.domain.model.Comprobante;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.model.FacturacionElectronica;
import um.tesoreria.core.repository.FacturacionElectronicaRepository;
import um.tesoreria.core.service.ChequeraFacturacionElectronicaService;
import um.tesoreria.core.service.FacturacionElectronicaService;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PagoFacturableAdapter implements PagoFacturableRepository {

    private final PagoFacturableCriteriaRepository criteriaRepository;
    private final ChequeraPagoService chequeraPagoService;
    private final ChequeraFacturacionElectronicaService delegacionService;
    private final ComprobanteService comprobanteService;
    private final FacturacionElectronicaService facturacionElectronicaService;
    private final FacturacionElectronicaRepository facturacionElectronicaRepository;

    @Override
    public List<Long> findCandidatos(OffsetDateTime desde, OffsetDateTime hasta, int tipoPagoMinimo,
                                     Long afterId, int limite) {
        return criteriaRepository.findCandidatos(desde, hasta, tipoPagoMinimo, afterId, limite);
    }

    @Override
    public Optional<PagoFacturable> findPago(Long chequeraPagoId) {
        try {
            ChequeraPago pago = chequeraPagoService.findByChequeraPagoId(chequeraPagoId);
            ChequeraCuota cuota = pago.getChequeraCuota();
            ChequeraSerie serie = cuota == null ? null : cuota.getChequeraSerie();
            Persona persona = serie == null ? null : serie.getPersona();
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
        return delegacionService.findOptionalByChequeraId(chequeraId)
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
            Comprobante comprobante = comprobanteService.findByComprobanteId(comprobanteId);
            return Optional.of(ComprobanteFacturacion.builder()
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
        return facturacionElectronicaService.existsByChequeraPagoId(chequeraPagoId);
    }

    @Override
    public Optional<Long> findFacturaId(Long chequeraPagoId) {
        return facturacionElectronicaRepository.findByChequeraPagoId(chequeraPagoId)
                .map(FacturacionElectronica::getFacturacionElectronicaId);
    }

    @Override
    public Optional<Long> findUltimoNumeroComprobante(Integer comprobanteId) {
        return facturacionElectronicaRepository
                .findTopByComprobanteIdAndNumeroComprobanteIsNotNullOrderByNumeroComprobanteDesc(comprobanteId)
                .map(FacturacionElectronica::getNumeroComprobante);
    }

    @Override
    public FacturaElectronicaRegistro guardarFactura(FacturaElectronicaRegistro registro) {
        FacturacionElectronica entity = FacturacionElectronica.builder()
                .chequeraPagoId(registro.getChequeraPagoId())
                .comprobanteId(registro.getComprobanteId())
                .numeroComprobante(registro.getNumeroComprobante())
                .personaId(registro.getPersonaId())
                .tipoDocumento(registro.getTipoDocumento())
                .apellido(registro.getApellido())
                .nombre(registro.getNombre())
                .cuit(registro.getCuit())
                .condicionIva(registro.getCondicionIva())
                .importe(registro.getImporte())
                .cae(registro.getCae())
                .fechaRecibo(registro.getFechaRecibo())
                .fechaVencimientoCae(registro.getFechaVencimientoCae())
                .enviada((byte) 0)
                .retries(0)
                .build();
        FacturacionElectronica saved = facturacionElectronicaService.add(entity);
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
