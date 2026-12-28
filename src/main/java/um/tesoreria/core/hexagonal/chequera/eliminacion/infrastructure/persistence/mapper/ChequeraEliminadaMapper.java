package um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.model.ChequeraEliminada;
import um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.persistence.entity.ChequeraEliminadaEntity;

@Component
public class ChequeraEliminadaMapper {

    public ChequeraEliminada toDomain(ChequeraEliminadaEntity entity) {
        if (entity == null) return null;
        return ChequeraEliminada.builder()
                .chequeraEliminadaId(entity.getChequeraEliminadaId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .lectivoId(entity.getLectivoId())
                .arancelTipoId(entity.getArancelTipoId())
                .cursoId(entity.getCursoId())
                .asentado(entity.getAsentado())
                .geograficaId(entity.getGeograficaId())
                .fecha(entity.getFecha())
                .cuotasPagadas(entity.getCuotasPagadas())
                .observaciones(entity.getObservaciones())
                .alternativaId(entity.getAlternativaId())
                .algoPagado(entity.getAlgoPagado())
                .tipoImpresionId(entity.getTipoImpresionId())
                .usuarioId(entity.getUsuarioId())
                .build();
    }

    public ChequeraEliminadaEntity toEntity(ChequeraEliminada domain) {
        if (domain == null) return null;
        ChequeraEliminadaEntity entity = new ChequeraEliminadaEntity();
        entity.setChequeraEliminadaId(domain.getChequeraEliminadaId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setTipoChequeraId(domain.getTipoChequeraId());
        entity.setChequeraSerieId(domain.getChequeraSerieId());
        entity.setPersonaId(domain.getPersonaId());
        entity.setDocumentoId(domain.getDocumentoId());
        entity.setLectivoId(domain.getLectivoId());
        entity.setArancelTipoId(domain.getArancelTipoId());
        entity.setCursoId(domain.getCursoId());
        entity.setAsentado(domain.getAsentado());
        entity.setGeograficaId(domain.getGeograficaId());
        entity.setFecha(domain.getFecha());
        entity.setCuotasPagadas(domain.getCuotasPagadas());
        entity.setObservaciones(domain.getObservaciones());
        entity.setAlternativaId(domain.getAlternativaId());
        entity.setAlgoPagado(domain.getAlgoPagado());
        entity.setTipoImpresionId(domain.getTipoImpresionId());
        entity.setUsuarioId(domain.getUsuarioId());
        return entity;
    }

}
