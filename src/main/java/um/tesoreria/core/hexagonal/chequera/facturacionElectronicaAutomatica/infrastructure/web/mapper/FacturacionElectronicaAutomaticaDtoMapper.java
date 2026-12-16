package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PaginaTrabajosFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ResultadoProcesamiento;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ResumenFacturacionAutomatica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.TrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.PaginaTrabajosResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.ResultadoProcesamientoResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.ResumenFacturacionAutomaticaResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.TrabajoFacturacionResponse;

import java.util.List;

@Component
public class FacturacionElectronicaAutomaticaDtoMapper {

    public TrabajoFacturacionResponse toResponse(TrabajoFacturacion trabajo) {
        if (trabajo == null) {
            return null;
        }
        return TrabajoFacturacionResponse.builder()
                .trabajoId(trabajo.getTrabajoId())
                .chequeraPagoId(trabajo.getChequeraPagoId())
                .estado(trabajo.getEstado() == null ? null : trabajo.getEstado().name())
                .intentos(trabajo.getIntentos())
                .proximoIntento(trabajo.getProximoIntento())
                .leaseHasta(trabajo.getLeaseHasta())
                .heartbeat(trabajo.getHeartbeat())
                .facturacionElectronicaId(trabajo.getFacturacionElectronicaId())
                .ultimoErrorCodigo(trabajo.getUltimoErrorCodigo())
                .ultimoErrorMensaje(trabajo.getUltimoErrorMensaje())
                .creado(trabajo.getCreado())
                .actualizado(trabajo.getActualizado())
                .emitido(trabajo.getEmitido())
                .build();
    }

    public ResumenFacturacionAutomaticaResponse toResponse(ResumenFacturacionAutomatica resumen) {
        if (resumen == null) {
            return null;
        }
        return ResumenFacturacionAutomaticaResponse.builder()
                .total(resumen.getTotal())
                .pendientes(resumen.getPendientes())
                .enProceso(resumen.getEnProceso())
                .emitidas(resumen.getEmitidas())
                .errorTransitorio(resumen.getErrorTransitorio())
                .rechazadas(resumen.getRechazadas())
                .requiereRevision(resumen.getRequiereRevision())
                .ultimoEmitido(resumen.getUltimoEmitido())
                .build();
    }

    public PaginaTrabajosResponse toResponse(PaginaTrabajosFacturacion pagina) {
        if (pagina == null) {
            return null;
        }
        List<TrabajoFacturacionResponse> trabajos = pagina.getTrabajos() == null
                ? List.of()
                : pagina.getTrabajos().stream().map(this::toResponse).toList();
        return PaginaTrabajosResponse.builder()
                .trabajos(trabajos)
                .page(pagina.getPage())
                .size(pagina.getSize())
                .totalElements(pagina.getTotalElements())
                .totalPages(pagina.getTotalPages())
                .build();
    }

    public ResultadoProcesamientoResponse toResponse(ResultadoProcesamiento resultado) {
        if (resultado == null) {
            return null;
        }
        return ResultadoProcesamientoResponse.builder()
                .procesados(resultado.getProcesados())
                .emitidas(resultado.getEmitidas())
                .rechazadas(resultado.getRechazadas())
                .transitorias(resultado.getTransitorias())
                .revision(resultado.getRevision())
                .omitidas(resultado.getOmitidas())
                .circuitOpen(resultado.isCircuitOpen())
                .build();
    }
}
