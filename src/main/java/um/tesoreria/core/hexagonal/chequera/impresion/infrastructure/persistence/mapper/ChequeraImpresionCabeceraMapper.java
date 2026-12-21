package um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.entity.ChequeraImpresionCabeceraEntity;

@Component
public class ChequeraImpresionCabeceraMapper {

    public ChequeraImpresionCabecera toDomain(ChequeraImpresionCabeceraEntity entity) {
        if (entity == null) return null;
        return ChequeraImpresionCabecera.builder()
                .chequeraImpresionCabeceraId(entity.getChequeraImpresionCabeceraId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .fecha(entity.getFecha())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .lectivoId(entity.getLectivoId())
                .geograficaId(entity.getGeograficaId())
                .arancelTipoId(entity.getArancelTipoId())
                .alternativaId(entity.getAlternativaId())
                .usuarioId(entity.getUsuarioId())
                .version(entity.getVersion())
                .hpum(entity.getHpum())
                .becaPorcentaje(entity.getBecaPorcentaje())
                .becaResolucion(entity.getBecaResolucion())
                .becaFecha(entity.getBecaFecha())
                .becaUserId(entity.getBecaUserId())
                .build();
    }

    public ChequeraImpresionCabeceraEntity toEntity(ChequeraImpresionCabecera domain) {
        if (domain == null) return null;
        ChequeraImpresionCabeceraEntity entity = new ChequeraImpresionCabeceraEntity();
        entity.setChequeraImpresionCabeceraId(domain.getChequeraImpresionCabeceraId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setTipoChequeraId(domain.getTipoChequeraId());
        entity.setChequeraSerieId(domain.getChequeraSerieId());
        entity.setFecha(domain.getFecha());
        entity.setPersonaId(domain.getPersonaId());
        entity.setDocumentoId(domain.getDocumentoId());
        entity.setLectivoId(domain.getLectivoId());
        entity.setGeograficaId(domain.getGeograficaId());
        entity.setArancelTipoId(domain.getArancelTipoId());
        entity.setAlternativaId(domain.getAlternativaId());
        entity.setUsuarioId(domain.getUsuarioId());
        entity.setVersion(domain.getVersion());
        entity.setHpum(domain.getHpum());
        entity.setBecaPorcentaje(domain.getBecaPorcentaje());
        entity.setBecaResolucion(domain.getBecaResolucion());
        entity.setBecaFecha(domain.getBecaFecha());
        entity.setBecaUserId(domain.getBecaUserId());
        return entity;
    }
}
