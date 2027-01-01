package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.audit.AuditBulkScope;
import um.tesoreria.core.audit.AuditBulkService;
import um.tesoreria.core.audit.BulkContext;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaLoteAuditoriaPort;

import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
public class FacturacionElectronicaLoteAuditoriaAdapter implements FacturacionElectronicaLoteAuditoriaPort {

    private final AuditBulkService auditBulkService;

    @Override
    public <T> T ejecutarEnLote(String scope, Supplier<T> accion) {
        try (AuditBulkScope ignored = auditBulkService.begin(BulkContext.of(scope, null, null, null))) {
            return accion.get();
        }
    }
}
