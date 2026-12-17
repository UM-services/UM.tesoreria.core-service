package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.ResumenEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto.EnvioFacturacionResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto.EnvioReclamadoResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto.ResumenEnvioFacturacionResponse;

import java.util.List;

@Component
public class EnvioFacturacionDtoMapper {

    public EnvioReclamadoResponse toReclamado(EnvioFacturacion envio) {
        if (envio == null) {
            return null;
        }
        return EnvioReclamadoResponse.builder()
                .facturacionElectronicaId(envio.getFacturacionElectronicaId())
                .estado(envio.getEstado() == null ? null : envio.getEstado().name())
                .intentos(envio.getIntentos())
                .leaseToken(envio.getLeaseToken())
                .leaseHasta(envio.getLeaseHasta())
                .prioridad(envio.getPrioridad())
                .proximoIntento(envio.getProximoIntento())
                .build();
    }

    public EnvioFacturacionResponse toResponse(EnvioFacturacion envio) {
        if (envio == null) {
            return null;
        }
        return EnvioFacturacionResponse.builder()
                .facturacionElectronicaId(envio.getFacturacionElectronicaId())
                .estado(envio.getEstado() == null ? null : envio.getEstado().name())
                .intentos(envio.getIntentos())
                .proximoIntento(envio.getProximoIntento())
                .leaseHasta(envio.getLeaseHasta())
                .prioridad(envio.getPrioridad())
                .errorCodigo(envio.getErrorCodigo())
                .errorMensaje(envio.getErrorMensaje())
                .enviadoAt(envio.getEnviadoAt())
                .created(envio.getCreated())
                .updated(envio.getUpdated())
                .build();
    }

    public ResumenEnvioFacturacionResponse toResponse(ResumenEnvioFacturacion resumen) {
        if (resumen == null) {
            return null;
        }
        List<EnvioFacturacionResponse> errores = resumen.getUltimosErrores() == null
                ? List.of()
                : resumen.getUltimosErrores().stream().map(this::toResponse).toList();
        return ResumenEnvioFacturacionResponse.builder()
                .total(resumen.getTotal())
                .pendientes(resumen.getPendientes())
                .enviando(resumen.getEnviando())
                .enviadas(resumen.getEnviadas())
                .errorTransitorio(resumen.getErrorTransitorio())
                .errorDefinitivo(resumen.getErrorDefinitivo())
                .prioritarios(resumen.getPrioritarios())
                .pendienteMasAntiguo(toResponse(resumen.getPendienteMasAntiguo()))
                .proximoIntento(resumen.getProximoIntento())
                .ultimoEnviadoAt(resumen.getUltimoEnviadoAt())
                .ultimoError(toResponse(resumen.getUltimoError()))
                .ultimosErrores(errores)
                .build();
    }
}
