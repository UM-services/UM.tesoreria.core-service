package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieAlta;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieAltaFull;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieAltaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieAltaFullEntity;

@Component
public class ChequeraSerieAltaMapper {
    public ChequeraSerieAlta toDomain(ChequeraSerieAltaEntity e) {
        if (e == null) return null;
        return ChequeraSerieAlta.builder()
                .chequeraId(e.getChequeraId()).facultadId(e.getFacultadId()).tipoChequeraId(e.getTipoChequeraId())
                .chequeraSerieId(e.getChequeraSerieId()).personaId(e.getPersonaId()).documentoId(e.getDocumentoId())
                .lectivoId(e.getLectivoId()).arancelTipoId(e.getArancelTipoId()).cursoId(e.getCursoId())
                .asentado(e.getAsentado()).geograficaId(e.getGeograficaId()).fecha(e.getFecha())
                .cuotasPagadas(e.getCuotasPagadas()).observaciones(e.getObservaciones())
                .alternativaId(e.getAlternativaId()).algoPagado(e.getAlgoPagado())
                .tipoImpresionId(e.getTipoImpresionId()).flagPayperTic(e.getFlagPayperTic())
                .usuarioId(e.getUsuarioId()).enviado(e.getEnviado()).build();
    }

    public ChequeraSerieAltaFull toDomain(ChequeraSerieAltaFullEntity e) {
        if (e == null) return null;
        return ChequeraSerieAltaFull.builder()
                .chequeraId(e.getChequeraId()).facultadId(e.getFacultadId()).tipoChequeraId(e.getTipoChequeraId())
                .chequeraSerieId(e.getChequeraSerieId()).personaId(e.getPersonaId()).documentoId(e.getDocumentoId())
                .lectivoId(e.getLectivoId()).arancelTipoId(e.getArancelTipoId()).cursoId(e.getCursoId())
                .asentado(e.getAsentado()).geograficaId(e.getGeograficaId()).fecha(e.getFecha())
                .cuotasPagadas(e.getCuotasPagadas()).observaciones(e.getObservaciones())
                .alternativaId(e.getAlternativaId()).algoPagado(e.getAlgoPagado())
                .tipoImpresionId(e.getTipoImpresionId()).flagPayperTic(e.getFlagPayperTic())
                .usuarioId(e.getUsuarioId()).enviado(e.getEnviado()).build();
    }
}
