package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequera;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.persistence.entity.ProcesoChequeraEntity;

@Component
public class ProcesoChequeraMapper {

    public ProcesoChequeraEntity toEntity(ProcesoChequera proceso) {
        return ProcesoChequeraEntity.builder()
                .procesoId(proceso.getProcesoId())
                .lectivoId(proceso.getLectivoId())
                .facultadId(proceso.getFacultadId())
                .geograficaId(proceso.getGeograficaId())
                .claseChequeraId(proceso.getClaseChequeraId())
                .origen(proceso.getOrigen())
                .soloNoEnviadas(proceso.isSoloNoEnviadas())
                .codigoBarras(proceso.isCodigoBarras())
                .estado(proceso.getEstado())
                .jobEmisionId(proceso.getJobEmisionId())
                .jobDebitosId(proceso.getJobDebitosId())
                .jobMailingId(proceso.getJobMailingId())
                .totalBorradores(proceso.getTotalBorradores())
                .emitidasOk(proceso.getEmitidasOk())
                .emitidasOmitidas(proceso.getEmitidasOmitidas())
                .emitidasError(proceso.getEmitidasError())
                .debitosOk(proceso.getDebitosOk())
                .debitosError(proceso.getDebitosError())
                .enviadasOk(proceso.getEnviadasOk())
                .enviadasOmitidas(proceso.getEnviadasOmitidas())
                .enviadasError(proceso.getEnviadasError())
                .usuarioId(proceso.getUsuarioId())
                .usuarioLogin(proceso.getUsuarioLogin())
                .heartbeat(proceso.getHeartbeat())
                .iniciado(proceso.getIniciado())
                .finalizado(proceso.getFinalizado())
                .mensaje(proceso.getMensaje())
                .build();
    }

    public ProcesoChequera toDomain(ProcesoChequeraEntity entity) {
        return ProcesoChequera.builder()
                .procesoId(entity.getProcesoId())
                .lectivoId(entity.getLectivoId())
                .facultadId(entity.getFacultadId())
                .geograficaId(entity.getGeograficaId())
                .claseChequeraId(entity.getClaseChequeraId())
                .origen(entity.getOrigen())
                .soloNoEnviadas(entity.isSoloNoEnviadas())
                .codigoBarras(entity.isCodigoBarras())
                .estado(entity.getEstado())
                .jobEmisionId(entity.getJobEmisionId())
                .jobDebitosId(entity.getJobDebitosId())
                .jobMailingId(entity.getJobMailingId())
                .totalBorradores(entity.getTotalBorradores())
                .emitidasOk(entity.getEmitidasOk())
                .emitidasOmitidas(entity.getEmitidasOmitidas())
                .emitidasError(entity.getEmitidasError())
                .debitosOk(entity.getDebitosOk())
                .debitosError(entity.getDebitosError())
                .enviadasOk(entity.getEnviadasOk())
                .enviadasOmitidas(entity.getEnviadasOmitidas())
                .enviadasError(entity.getEnviadasError())
                .usuarioId(entity.getUsuarioId())
                .usuarioLogin(entity.getUsuarioLogin())
                .heartbeat(entity.getHeartbeat())
                .iniciado(entity.getIniciado())
                .finalizado(entity.getFinalizado())
                .mensaje(entity.getMensaje())
                .build();
    }
}
