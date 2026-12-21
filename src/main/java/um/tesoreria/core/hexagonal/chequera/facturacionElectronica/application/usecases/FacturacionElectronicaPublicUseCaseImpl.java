package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service.DelegacionFacturacionElectronicaService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service.FacturacionElectronicaService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.FacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.FacturacionElectronicaPublicUseCase;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FacturacionElectronicaPublicUseCaseImpl implements FacturacionElectronicaPublicUseCase {

    private final FacturacionElectronicaService facturacionElectronicaService;
    private final DelegacionFacturacionElectronicaService delegacionFacturacionElectronicaService;

    @Override
    public List<Long> findChequeraPagoIdsFacturados(List<Long> chequeraPagoIds) {
        return facturacionElectronicaService.findAllByChequeraPagoIds(chequeraPagoIds).stream()
                .map(FacturacionElectronica::getChequeraPagoId)
                .toList();
    }

    @Override
    public boolean existsByChequeraPagoId(Long chequeraPagoId) {
        return facturacionElectronicaService.existsByChequeraPagoId(chequeraPagoId);
    }

    @Override
    public Optional<Long> findFacturacionElectronicaIdByChequeraPagoId(Long chequeraPagoId) {
        return facturacionElectronicaService.findOptionalByChequeraPagoId(chequeraPagoId)
                .map(FacturacionElectronica::getFacturacionElectronicaId);
    }

    @Override
    public Optional<Long> findUltimoNumeroComprobante(Integer comprobanteId) {
        return facturacionElectronicaService.findUltimoNumeroComprobante(comprobanteId);
    }

    @Override
    public Optional<DelegacionFacturacionElectronica> findDelegacionByChequeraId(Long chequeraId) {
        return delegacionFacturacionElectronicaService.findOptionalByChequeraId(chequeraId);
    }

    @Override
    public FacturacionElectronica addFacturacion(FacturacionElectronicaSolicitud solicitud) {
        return facturacionElectronicaService.add(FacturacionElectronica.builder()
                .chequeraPagoId(solicitud.chequeraPagoId())
                .comprobanteId(solicitud.comprobanteId())
                .numeroComprobante(solicitud.numeroComprobante())
                .personaId(solicitud.personaId())
                .tipoDocumento(solicitud.tipoDocumento())
                .apellido(solicitud.apellido())
                .nombre(solicitud.nombre())
                .cuit(solicitud.cuit())
                .condicionIva(solicitud.condicionIva())
                .importe(solicitud.importe())
                .cae(solicitud.cae())
                .fechaRecibo(solicitud.fechaRecibo())
                .fechaVencimientoCae(solicitud.fechaVencimientoCae())
                .build());
    }
}
