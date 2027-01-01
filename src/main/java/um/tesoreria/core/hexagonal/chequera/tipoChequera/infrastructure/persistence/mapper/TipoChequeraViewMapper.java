package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraLectivoSede;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraSede;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraLectivoSedeEntity;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraSedeEntity;

@Component
public class TipoChequeraViewMapper {

    public TipoChequeraSede toDomain(TipoChequeraSedeEntity entity) {
        if (entity == null) return null;
        return TipoChequeraSede.builder().tipoChequeraId(entity.getTipoChequeraId())
                .nombre(entity.getNombre()).geograficaId(entity.getGeograficaId()).sede(entity.getSede())
                .claseChequeraId(entity.getClaseChequeraId()).build();
    }

    public TipoChequeraLectivoSede toDomain(TipoChequeraLectivoSedeEntity entity) {
        if (entity == null) return null;
        return TipoChequeraLectivoSede.builder().tipoChequeraId(entity.getTipoChequeraId())
                .facultadId(entity.getFacultadId()).lectivoId(entity.getLectivoId())
                .geograficaId(entity.getGeograficaId()).nombre(entity.getNombre())
                .prefijo(entity.getPrefijo()).claseChequeraId(entity.getClaseChequeraId())
                .imprimir(entity.getImprimir()).contado(entity.getContado()).sede(entity.getSede()).build();
    }
}
