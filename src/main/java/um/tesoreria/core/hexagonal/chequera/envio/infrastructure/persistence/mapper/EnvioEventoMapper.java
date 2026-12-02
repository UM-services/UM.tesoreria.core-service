package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioEvento;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity.EnvioEventoEntity;

import java.time.ZoneId;

@Component
public class EnvioEventoMapper {

    public EnvioEventoEntity toEntity(EnvioEvento evento) {
        return EnvioEventoEntity.builder()
                .eventoId(evento.getEventoId())
                .solicitudId(evento.getSolicitudId())
                .chequeraId(evento.getChequeraId())
                .facultadId(evento.getFacultadId())
                .tipoChequeraId(evento.getTipoChequeraId())
                .chequeraSerieId(evento.getChequeraSerieId())
                .lectivoId(evento.getLectivoId())
                .jobId(evento.getJobId())
                .origen(evento.getOrigen())
                .tipo(evento.getTipo())
                .estado(evento.getEstado())
                .intento(evento.getIntento())
                .operador(evento.getOperador())
                .mensaje(evento.getMensaje())
                .build();
    }

    public EnvioEvento toDomain(EnvioEventoEntity entity) {
        return EnvioEvento.builder()
                .eventoId(entity.getEventoId())
                .solicitudId(entity.getSolicitudId())
                .chequeraId(entity.getChequeraId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .lectivoId(entity.getLectivoId())
                .jobId(entity.getJobId())
                .origen(entity.getOrigen())
                .tipo(entity.getTipo())
                .estado(entity.getEstado())
                .intento(entity.getIntento())
                .operador(entity.getOperador())
                .mensaje(entity.getMensaje())
                .created(entity.getCreated() == null ? null
                        : entity.getCreated().atZone(ZoneId.systemDefault()).toOffsetDateTime())
                .build();
    }

}
