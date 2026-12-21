package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraSerieReemplazoEntity;

@Component
public class ChequeraSerieReemplazoMapper {
    public ChequeraSerieReemplazo toDomain(ChequeraSerieReemplazoEntity e) {
        if (e == null) return null;
        return ChequeraSerieReemplazo.builder()
                .chequeraReemplazoId(e.getChequeraReemplazoId()).facultadId(e.getFacultadId())
                .tipoChequeraId(e.getTipoChequeraId()).chequeraSerieId(e.getChequeraSerieId())
                .personaId(e.getPersonaId()).documentoId(e.getDocumentoId()).lectivoId(e.getLectivoId())
                .arancelTipoId(e.getArancelTipoId()).cursoId(e.getCursoId()).asentado(e.getAsentado())
                .geograficaId(e.getGeograficaId()).fecha(e.getFecha()).cuotasPagadas(e.getCuotasPagadas())
                .observaciones(e.getObservaciones()).alternativaId(e.getAlternativaId()).algoPagado(e.getAlgoPagado())
                .tipoImpresionId(e.getTipoImpresionId()).usuarioId(e.getUsuarioId()).build();
    }
    public ChequeraSerieReemplazoEntity toEntity(ChequeraSerieReemplazo d) {
        if (d == null) return null;
        return ChequeraSerieReemplazoEntity.builder()
                .chequeraReemplazoId(d.getChequeraReemplazoId()).facultadId(d.getFacultadId())
                .tipoChequeraId(d.getTipoChequeraId()).chequeraSerieId(d.getChequeraSerieId())
                .personaId(d.getPersonaId()).documentoId(d.getDocumentoId()).lectivoId(d.getLectivoId())
                .arancelTipoId(d.getArancelTipoId()).cursoId(d.getCursoId()).asentado(d.getAsentado())
                .geograficaId(d.getGeograficaId()).fecha(d.getFecha()).cuotasPagadas(d.getCuotasPagadas())
                .observaciones(d.getObservaciones()).alternativaId(d.getAlternativaId()).algoPagado(d.getAlgoPagado())
                .tipoImpresionId(d.getTipoImpresionId()).usuarioId(d.getUsuarioId()).build();
    }
}
