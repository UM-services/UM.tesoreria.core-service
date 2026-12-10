package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaCuota;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvio;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEnvioFiltro;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.AuditoriaEvento;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto.AuditoriaCuotaResponse;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto.AuditoriaEnvioRequest;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto.AuditoriaEnvioResponse;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto.AuditoriaEventoResponse;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto.ReenvioChequeraResponse;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitud;

import java.util.List;

@Component
public class AuditoriaEnvioDtoMapper {

    public AuditoriaEnvioFiltro toFiltro(AuditoriaEnvioRequest request, Integer geograficaId) {
        return new AuditoriaEnvioFiltro(
                request == null ? null : request.personaId(),
                request == null ? null : request.documentoId(),
                request == null ? null : request.lectivoId(),
                geograficaId);
    }

    public AuditoriaEnvioResponse toResponse(AuditoriaEnvio envio) {
        return new AuditoriaEnvioResponse(
                envio.getChequeraId(),
                envio.getFacultadId(),
                envio.getFacultadNombre(),
                envio.getTipoChequeraId(),
                envio.getChequeraSerieId(),
                envio.getLectivoId(),
                envio.getLectivoNombre(),
                envio.getGeograficaId(),
                envio.getTipoChequera(),
                envio.getPersonaNombre(),
                envio.isEnviado(),
                envio.getEstado(),
                envio.getSolicitudEstado(),
                envio.getUltimoEnvio(),
                envio.getDestinatarios() == null ? List.of() : envio.getDestinatarios(),
                envio.getEventos() == null ? List.of() : envio.getEventos().stream().map(this::toResponse).toList());
    }

    private AuditoriaEventoResponse toResponse(AuditoriaEvento evento) {
        return new AuditoriaEventoResponse(
                evento.getTipo() == null ? null : evento.getTipo().name(),
                evento.getSubtipo(),
                evento.getFecha(),
                evento.getFechaHasta(),
                evento.getEstado(),
                evento.getOrigen(),
                evento.getJobId(),
                evento.getOperador(),
                evento.getIntentos(),
                evento.getMensaje(),
                evento.getCantidad(),
                evento.getReferenciaId(),
                evento.getBecaPorcentaje(),
                evento.getBecaResolucion(),
                evento.getBecaFecha(),
                evento.getCuotas() == null ? List.of()
                        : evento.getCuotas().stream().map(this::toResponse).toList());
    }

    private AuditoriaCuotaResponse toResponse(AuditoriaCuota cuota) {
        return new AuditoriaCuotaResponse(
                cuota.getProductoId(),
                cuota.getAlternativaId(),
                cuota.getCuotaId(),
                cuota.getTitulo(),
                cuota.getMes(),
                cuota.getAnio(),
                cuota.getCuotas(),
                cuota.getTotal(),
                cuota.getVencimiento1(),
                cuota.getImporte1(),
                cuota.getVencimiento2(),
                cuota.getImporte2(),
                cuota.getVencimiento3(),
                cuota.getImporte3());
    }

    public ReenvioChequeraResponse toResponse(EnvioSolicitud solicitud) {
        return new ReenvioChequeraResponse(
                solicitud.getSolicitudId(),
                solicitud.getChequeraId(),
                solicitud.getEstado() == null ? null : solicitud.getEstado().name(),
                solicitud.getIntentos(),
                solicitud.getEnviadoAt());
    }

}
