package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoFacturacionGateway;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.FacturacionElectronicaPublicUseCase;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ChequeraPagoFacturacionGatewayAdapter implements ChequeraPagoFacturacionGateway {

    private final FacturacionElectronicaPublicUseCase facturacionElectronicaPublicUseCase;

    @Override
    public Set<Long> findChequeraPagoIdsFacturados(List<Long> chequeraPagoIds) {
        if (chequeraPagoIds == null || chequeraPagoIds.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(facturacionElectronicaPublicUseCase.findChequeraPagoIdsFacturados(chequeraPagoIds));
    }
}
