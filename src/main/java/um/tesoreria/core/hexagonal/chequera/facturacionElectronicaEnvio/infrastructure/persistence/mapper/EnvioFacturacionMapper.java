package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.entity.EnvioFacturacionEntity;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class EnvioFacturacionMapper {

    public EnvioFacturacion toDomain(EnvioFacturacionEntity entity) {
        if (entity == null) {
            return null;
        }
        return EnvioFacturacion.builder()
                .facturacionElectronicaId(entity.getFacturacionElectronicaId())
                .estado(entity.getEstado())
                .intentos(entity.getIntentos())
                .proximoIntento(entity.getProximoIntento())
                .leaseHasta(entity.getLeaseHasta())
                .leaseToken(entity.getLeaseToken())
                .prioridad(entity.getPrioridad())
                .errorCodigo(entity.getErrorCodigo())
                .errorMensaje(entity.getErrorMensaje())
                .enviadoAt(entity.getEnviadoAt())
                .created(aOffset(entity.getCreated()))
                .updated(aOffset(entity.getUpdated()))
                .build();
    }

    public EnvioFacturacionEntity toEntity(EnvioFacturacion domain) {
        if (domain == null) {
            return null;
        }
        return EnvioFacturacionEntity.builder()
                .facturacionElectronicaId(domain.getFacturacionElectronicaId())
                .estado(domain.getEstado())
                .intentos(domain.getIntentos())
                .proximoIntento(domain.getProximoIntento())
                .leaseHasta(domain.getLeaseHasta())
                .leaseToken(domain.getLeaseToken())
                .prioridad(domain.getPrioridad())
                .errorCodigo(domain.getErrorCodigo())
                .errorMensaje(domain.getErrorMensaje())
                .enviadoAt(domain.getEnviadoAt())
                .build();
    }

    private OffsetDateTime aOffset(LocalDateTime value) {
        return value == null ? null : value.atOffset(ZoneOffset.UTC);
    }
}
