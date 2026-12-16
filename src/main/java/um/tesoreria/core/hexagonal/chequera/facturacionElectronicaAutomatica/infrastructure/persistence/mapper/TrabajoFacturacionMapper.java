package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.IntentoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.TrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.entity.IntentoFacturacionEntity;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.entity.TrabajoFacturacionEntity;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class TrabajoFacturacionMapper {

    public TrabajoFacturacionEntity toEntity(TrabajoFacturacion domain) {
        if (domain == null) {
            return null;
        }
        return TrabajoFacturacionEntity.builder()
                .trabajoId(domain.getTrabajoId())
                .chequeraPagoId(domain.getChequeraPagoId())
                .estado(domain.getEstado())
                .intentos(domain.getIntentos())
                .proximoIntento(domain.getProximoIntento())
                .leaseHasta(domain.getLeaseHasta())
                .heartbeat(domain.getHeartbeat())
                .facturacionElectronicaId(domain.getFacturacionElectronicaId())
                .ultimoErrorCodigo(domain.getUltimoErrorCodigo())
                .ultimoErrorMensaje(domain.getUltimoErrorMensaje())
                .emitido(domain.getEmitido())
                .build();
    }

    public TrabajoFacturacion toDomain(TrabajoFacturacionEntity entity) {
        if (entity == null) {
            return null;
        }
        return TrabajoFacturacion.builder()
                .trabajoId(entity.getTrabajoId())
                .chequeraPagoId(entity.getChequeraPagoId())
                .estado(entity.getEstado())
                .intentos(entity.getIntentos())
                .proximoIntento(entity.getProximoIntento())
                .leaseHasta(entity.getLeaseHasta())
                .heartbeat(entity.getHeartbeat())
                .facturacionElectronicaId(entity.getFacturacionElectronicaId())
                .ultimoErrorCodigo(entity.getUltimoErrorCodigo())
                .ultimoErrorMensaje(entity.getUltimoErrorMensaje())
                .creado(aOffset(entity.getCreated()))
                .actualizado(aOffset(entity.getUpdated()))
                .emitido(entity.getEmitido())
                .build();
    }

    public IntentoFacturacionEntity toEntity(IntentoFacturacion domain) {
        if (domain == null) {
            return null;
        }
        return IntentoFacturacionEntity.builder()
                .intentoId(domain.getIntentoId())
                .trabajoId(domain.getTrabajoId())
                .chequeraPagoId(domain.getChequeraPagoId())
                .numeroIntento(domain.getNumeroIntento())
                .estado(domain.getEstado())
                .numeroEsperado(domain.getNumeroEsperado())
                .numeroComprobante(domain.getNumeroComprobante())
                .cae(domain.getCae())
                .vencimientoCae(domain.getVencimientoCae())
                .resultado(domain.getResultado())
                .importe(domain.getImporte())
                .documento(domain.getDocumento())
                .solicitud(domain.getSolicitud())
                .respuesta(domain.getRespuesta())
                .errorCodigo(domain.getErrorCodigo())
                .errorMensaje(domain.getErrorMensaje())
                .fechaSolicitud(domain.getFechaSolicitud())
                .fechaRespuesta(domain.getFechaRespuesta())
                .build();
    }

    public IntentoFacturacion toDomain(IntentoFacturacionEntity entity) {
        if (entity == null) {
            return null;
        }
        return IntentoFacturacion.builder()
                .intentoId(entity.getIntentoId())
                .trabajoId(entity.getTrabajoId())
                .chequeraPagoId(entity.getChequeraPagoId())
                .numeroIntento(entity.getNumeroIntento())
                .estado(entity.getEstado())
                .numeroEsperado(entity.getNumeroEsperado())
                .numeroComprobante(entity.getNumeroComprobante())
                .cae(entity.getCae())
                .vencimientoCae(entity.getVencimientoCae())
                .resultado(entity.getResultado())
                .importe(entity.getImporte())
                .documento(entity.getDocumento())
                .solicitud(entity.getSolicitud())
                .respuesta(entity.getRespuesta())
                .errorCodigo(entity.getErrorCodigo())
                .errorMensaje(entity.getErrorMensaje())
                .fechaSolicitud(entity.getFechaSolicitud())
                .fechaRespuesta(entity.getFechaRespuesta())
                .creado(aOffset(entity.getCreated()))
                .actualizado(aOffset(entity.getUpdated()))
                .build();
    }

    private OffsetDateTime aOffset(java.time.LocalDateTime value) {
        return value == null ? null : value.atOffset(ZoneOffset.UTC);
    }
}
