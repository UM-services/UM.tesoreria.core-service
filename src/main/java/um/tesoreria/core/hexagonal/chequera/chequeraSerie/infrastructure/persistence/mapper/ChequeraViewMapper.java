package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraClase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraIncompleta;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraKey;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraPreuniv;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraClaseEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraIncompletaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraKeyEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraPreunivEntity;

@Component
public class ChequeraViewMapper {
    public ChequeraIncompleta toDomain(ChequeraIncompletaEntity e) {
        if (e == null) return null;
        return ChequeraIncompleta.builder().chequeraId(e.getChequeraId()).facultadId(e.getFacultadId())
                .tipoChequeraId(e.getTipoChequeraId()).chequeraSerieId(e.getChequeraSerieId())
                .personaId(e.getPersonaId()).documentoId(e.getDocumentoId()).lectivoId(e.getLectivoId())
                .arancelTipoId(e.getArancelTipoId()).cursoId(e.getCursoId()).asentado(e.getAsentado())
                .geograficaId(e.getGeograficaId()).fecha(e.getFecha()).cuotasPagadas(e.getCuotasPagadas())
                .observaciones(e.getObservaciones()).alternativaId(e.getAlternativaId())
                .algoPagado(e.getAlgoPagado()).tipoImpresionId(e.getTipoImpresionId())
                .flagPayperTic(e.getFlagPayperTic()).usuarioId(e.getUsuarioId()).enviado(e.getEnviado())
                .build();
    }

    public ChequeraKey toDomain(ChequeraKeyEntity e) {
        if (e == null) return null;
        return ChequeraKey.builder().chequeraId(e.getChequeraId()).facultadId(e.getFacultadId())
                .tipoChequeraId(e.getTipoChequeraId()).chequeraSerieId(e.getChequeraSerieId())
                .personaId(e.getPersonaId()).documentoId(e.getDocumentoId()).lectivoId(e.getLectivoId())
                .arancelTipoId(e.getArancelTipoId()).cursoId(e.getCursoId()).asentado(e.getAsentado())
                .geograficaId(e.getGeograficaId()).fecha(e.getFecha()).cuotasPagadas(e.getCuotasPagadas())
                .observaciones(e.getObservaciones()).alternativaId(e.getAlternativaId())
                .algoPagado(e.getAlgoPagado()).tipoImpresionId(e.getTipoImpresionId())
                .flagPayperTic(e.getFlagPayperTic()).usuarioId(e.getUsuarioId()).enviado(e.getEnviado())
                .chequeraKey(e.getChequeraKey()).created(e.getCreated()).updated(e.getUpdated()).build();
    }

    public ChequeraPreuniv toDomain(ChequeraPreunivEntity e) {
        if (e == null) return null;
        return ChequeraPreuniv.builder().chequeraId(e.getChequeraId()).facultadId(e.getFacultadId())
                .tipoChequeraId(e.getTipoChequeraId()).chequeraSerieId(e.getChequeraSerieId())
                .lectivoId(e.getLectivoId()).geograficaId(e.getGeograficaId())
                .arancelTipoId(e.getArancelTipoId()).personaId(e.getPersonaId())
                .documentoId(e.getDocumentoId()).personaKey(e.getPersonaKey()).build();
    }

    public ChequeraClase toDomain(ChequeraClaseEntity e) {
        if (e == null) return null;
        return ChequeraClase.builder().chequeraId(e.getChequeraId()).claseChequeraId(e.getClaseChequeraId())
                .facultadId(e.getFacultadId()).tipoChequeraId(e.getTipoChequeraId())
                .chequeraSerieId(e.getChequeraSerieId()).personaId(e.getPersonaId())
                .documentoId(e.getDocumentoId()).lectivoId(e.getLectivoId())
                .arancelTipoId(e.getArancelTipoId()).cursoId(e.getCursoId()).asentado(e.getAsentado())
                .geograficaId(e.getGeograficaId()).fecha(e.getFecha()).cuotasPagadas(e.getCuotasPagadas())
                .observaciones(e.getObservaciones()).alternativaId(e.getAlternativaId())
                .algoPagado(e.getAlgoPagado()).tipoImpresionId(e.getTipoImpresionId())
                .flagPayperTic(e.getFlagPayperTic()).usuarioId(e.getUsuarioId()).enviado(e.getEnviado())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
