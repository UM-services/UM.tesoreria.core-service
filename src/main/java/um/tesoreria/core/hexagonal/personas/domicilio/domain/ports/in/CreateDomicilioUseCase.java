package um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface CreateDomicilioUseCase {
    Domicilio createDomicilio(Domicilio domicilio);

    default Domicilio createDomicilio(DomicilioSaveRequest request) {
        return createDomicilio(Domicilio.builder()
                .domicilioId(request.domicilioId())
                .personaId(request.personaId())
                .documentoId(request.documentoId())
                .fecha(request.fecha())
                .calle(request.calle())
                .puerta(request.puerta())
                .piso(request.piso())
                .dpto(request.dpto())
                .telefono(request.telefono())
                .movil(request.movil())
                .observaciones(request.observaciones())
                .codigoPostal(request.codigoPostal())
                .facultadId(request.facultadId())
                .provinciaId(request.provinciaId())
                .localidadId(request.localidadId())
                .emailPersonal(request.emailPersonal())
                .emailInstitucional(request.emailInstitucional())
                .laboral(request.laboral())
                .emailPagador(request.emailPagador())
                .build());
    }

    record DomicilioSaveRequest(Long domicilioId, BigDecimal personaId, Integer documentoId,
                                OffsetDateTime fecha, String calle, String puerta, String piso, String dpto,
                                String telefono, String movil, String observaciones, String codigoPostal,
                                Integer facultadId, Integer provinciaId, Integer localidadId, String emailPersonal,
                                String emailInstitucional, String laboral, String emailPagador) {
    }
}
