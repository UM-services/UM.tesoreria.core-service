package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetalle;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJob;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJobTarea;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.entity.PoliticaArancelariaDetalleEntity;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.entity.PoliticaArancelariaJobEntity;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.entity.PoliticaArancelariaJobTareaEntity;

@Component
public class PoliticaArancelariaJobMapper {

    public PoliticaArancelariaJobEntity toEntity(PoliticaArancelariaJob job) {
        return PoliticaArancelariaJobEntity.builder()
                .jobId(job.getJobId())
                .lectivoId(job.getLectivoId())
                .facultadId(job.getFacultadId())
                .geograficaId(job.getGeograficaId())
                .estado(job.getEstado())
                .dryRun(job.isDryRun())
                .plazoDias(job.getPlazoDias())
                .alcanceImportes(job.getAlcanceImportes())
                .usarReferencia(job.isUsarReferencia())
                .marcarManual(job.isMarcarManual())
                .totalTareas(job.getTotalTareas())
                .tareasOk(job.getTareasOk())
                .tareasOmitidas(job.getTareasOmitidas())
                .tareasError(job.getTareasError())
                .tareasPendientes(job.getTareasPendientes())
                .cuotasEvaluadas(job.getCuotasEvaluadas())
                .cuotasActualizadas(job.getCuotasActualizadas())
                .cuotasOmitidas(job.getCuotasOmitidas())
                .cuotasError(job.getCuotasError())
                .importe3Incremento(job.getImporte3Incremento() == null
                        ? java.math.BigDecimal.ZERO : job.getImporte3Incremento())
                .usuarioId(job.getUsuarioId())
                .usuarioLogin(job.getUsuarioLogin())
                .heartbeat(job.getHeartbeat())
                .iniciado(job.getIniciado())
                .finalizado(job.getFinalizado())
                .mensaje(job.getMensaje())
                .ultimaPersonaId(job.getUltimaPersonaId())
                .build();
    }

    public PoliticaArancelariaJob toDomain(PoliticaArancelariaJobEntity entity) {
        return PoliticaArancelariaJob.builder()
                .jobId(entity.getJobId())
                .lectivoId(entity.getLectivoId())
                .facultadId(entity.getFacultadId())
                .geograficaId(entity.getGeograficaId())
                .estado(entity.getEstado())
                .dryRun(entity.isDryRun())
                .plazoDias(entity.getPlazoDias())
                .alcanceImportes(entity.getAlcanceImportes())
                .usarReferencia(entity.isUsarReferencia())
                .marcarManual(entity.isMarcarManual())
                .totalTareas(entity.getTotalTareas())
                .tareasOk(entity.getTareasOk())
                .tareasOmitidas(entity.getTareasOmitidas())
                .tareasError(entity.getTareasError())
                .tareasPendientes(entity.getTareasPendientes())
                .cuotasEvaluadas(entity.getCuotasEvaluadas())
                .cuotasActualizadas(entity.getCuotasActualizadas())
                .cuotasOmitidas(entity.getCuotasOmitidas())
                .cuotasError(entity.getCuotasError())
                .importe3Incremento(entity.getImporte3Incremento())
                .usuarioId(entity.getUsuarioId())
                .usuarioLogin(entity.getUsuarioLogin())
                .heartbeat(entity.getHeartbeat())
                .iniciado(entity.getIniciado())
                .finalizado(entity.getFinalizado())
                .mensaje(entity.getMensaje())
                .ultimaPersonaId(entity.getUltimaPersonaId())
                .build();
    }

    public PoliticaArancelariaJobTareaEntity toEntity(PoliticaArancelariaJobTarea tarea) {
        return PoliticaArancelariaJobTareaEntity.builder()
                .tareaId(tarea.getTareaId())
                .jobId(tarea.getJobId())
                .personaId(tarea.getPersonaId())
                .documentoId(tarea.getDocumentoId())
                .estado(tarea.getEstado())
                .cuotasEvaluadas(tarea.getCuotasEvaluadas())
                .cuotasActualizadas(tarea.getCuotasActualizadas())
                .cuotasOmitidas(tarea.getCuotasOmitidas())
                .cuotasError(tarea.getCuotasError())
                .mensaje(tarea.getMensaje())
                .finalizado(tarea.getFinalizado())
                .build();
    }

    public PoliticaArancelariaJobTarea toDomain(PoliticaArancelariaJobTareaEntity entity) {
        return PoliticaArancelariaJobTarea.builder()
                .tareaId(entity.getTareaId())
                .jobId(entity.getJobId())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .estado(entity.getEstado())
                .cuotasEvaluadas(entity.getCuotasEvaluadas())
                .cuotasActualizadas(entity.getCuotasActualizadas())
                .cuotasOmitidas(entity.getCuotasOmitidas())
                .cuotasError(entity.getCuotasError())
                .mensaje(entity.getMensaje())
                .finalizado(entity.getFinalizado())
                .build();
    }

    public PoliticaArancelariaDetalleEntity toEntity(PoliticaArancelariaDetalle detalle) {
        return PoliticaArancelariaDetalleEntity.builder()
                .detalleId(detalle.getDetalleId())
                .jobId(detalle.getJobId())
                .tareaId(detalle.getTareaId())
                .chequeraCuotaId(detalle.getChequeraCuotaId())
                .cuotaKey(detalle.getCuotaKey())
                .personaId(detalle.getPersonaId())
                .documentoId(detalle.getDocumentoId())
                .estado(detalle.getEstado())
                .motivo(detalle.getMotivo())
                .importe3Antes(detalle.getImporte3Antes())
                .importe3Despues(detalle.getImporte3Despues())
                .vencimiento3Antes(detalle.getVencimiento3Antes())
                .vencimiento3Despues(detalle.getVencimiento3Despues())
                .manualAntes(detalle.getManualAntes())
                .manualDespues(detalle.getManualDespues())
                .referenciaKey(detalle.getReferenciaKey())
                .regla(detalle.getRegla())
                .valorReferencia(detalle.getValorReferencia())
                .created(detalle.getCreated())
                .build();
    }

    public PoliticaArancelariaDetalle toDomain(PoliticaArancelariaDetalleEntity entity) {
        return PoliticaArancelariaDetalle.builder()
                .detalleId(entity.getDetalleId())
                .jobId(entity.getJobId())
                .tareaId(entity.getTareaId())
                .chequeraCuotaId(entity.getChequeraCuotaId())
                .cuotaKey(entity.getCuotaKey())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .estado(entity.getEstado())
                .motivo(entity.getMotivo())
                .importe3Antes(entity.getImporte3Antes())
                .importe3Despues(entity.getImporte3Despues())
                .vencimiento3Antes(entity.getVencimiento3Antes())
                .vencimiento3Despues(entity.getVencimiento3Despues())
                .manualAntes(entity.getManualAntes())
                .manualDespues(entity.getManualDespues())
                .referenciaKey(entity.getReferenciaKey())
                .regla(entity.getRegla())
                .valorReferencia(entity.getValorReferencia())
                .created(entity.getCreated())
                .build();
    }
}
