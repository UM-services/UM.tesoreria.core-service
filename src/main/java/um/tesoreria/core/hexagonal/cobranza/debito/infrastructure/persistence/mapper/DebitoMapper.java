package um.tesoreria.core.hexagonal.cobranza.debito.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;
import um.tesoreria.core.hexagonal.cobranza.debito.infrastructure.persistence.entity.DebitoEntity;

@Component
public class DebitoMapper {

    public Debito toDomain(DebitoEntity entity) {
        if (entity == null) {
            return null;
        }
        return Debito.builder()
                .debitoId(entity.getDebitoId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .chequeraId(entity.getChequeraId())
                .productoId(entity.getProductoId())
                .alternativaId(entity.getAlternativaId())
                .cuotaId(entity.getCuotaId())
                .fechaVencimiento(entity.getFechaVencimiento())
                .fechaBaja(entity.getFechaBaja())
                .debitoTipoId(entity.getDebitoTipoId())
                .cbu(entity.getCbu())
                .numeroTarjeta(entity.getNumeroTarjeta())
                .observaciones(entity.getObservaciones())
                .fechaEnvio(entity.getFechaEnvio())
                .rechazado(entity.getRechazado())
                .motivoRechazo(entity.getMotivoRechazo())
                .archivoBancoId(entity.getArchivoBancoId())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public DebitoEntity toEntity(Debito domain) {
        if (domain == null) {
            return null;
        }
        return DebitoEntity.builder()
                .debitoId(domain.getDebitoId())
                .facultadId(domain.getFacultadId())
                .tipoChequeraId(domain.getTipoChequeraId())
                .chequeraSerieId(domain.getChequeraSerieId())
                .chequeraId(domain.getChequeraId())
                .productoId(domain.getProductoId())
                .alternativaId(domain.getAlternativaId())
                .cuotaId(domain.getCuotaId())
                .fechaVencimiento(domain.getFechaVencimiento())
                .fechaBaja(domain.getFechaBaja())
                .debitoTipoId(domain.getDebitoTipoId())
                .cbu(domain.getCbu())
                .numeroTarjeta(domain.getNumeroTarjeta())
                .observaciones(domain.getObservaciones())
                .fechaEnvio(domain.getFechaEnvio())
                .rechazado(domain.getRechazado())
                .motivoRechazo(domain.getMotivoRechazo())
                .archivoBancoId(domain.getArchivoBancoId())
                .build();
    }

    public void copyBusinessFields(DebitoEntity target, Debito source) {
        target.setFacultadId(source.getFacultadId());
        target.setTipoChequeraId(source.getTipoChequeraId());
        target.setChequeraSerieId(source.getChequeraSerieId());
        target.setChequeraId(source.getChequeraId());
        target.setProductoId(source.getProductoId());
        target.setAlternativaId(source.getAlternativaId());
        target.setCuotaId(source.getCuotaId());
        target.setFechaVencimiento(source.getFechaVencimiento());
        target.setFechaBaja(source.getFechaBaja());
        target.setDebitoTipoId(source.getDebitoTipoId());
        target.setCbu(source.getCbu());
        target.setNumeroTarjeta(source.getNumeroTarjeta());
        target.setObservaciones(source.getObservaciones());
        target.setFechaEnvio(source.getFechaEnvio());
        target.setRechazado(source.getRechazado());
        target.setMotivoRechazo(source.getMotivoRechazo());
        target.setArchivoBancoId(source.getArchivoBancoId());
    }
}
