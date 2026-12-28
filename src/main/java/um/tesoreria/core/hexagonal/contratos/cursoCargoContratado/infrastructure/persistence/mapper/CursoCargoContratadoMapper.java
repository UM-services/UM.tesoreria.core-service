package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratado;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.persistence.entity.CursoCargoContratadoEntity;

@Component
public class CursoCargoContratadoMapper {

    public CursoCargoContratado toDomainModel(CursoCargoContratadoEntity cursoCargoContratadoEntity) {
        if (cursoCargoContratadoEntity == null) {
            return null;
        }
        return CursoCargoContratado
                .builder()
                .cursoCargoContratadoId(cursoCargoContratadoEntity.getCursoCargoContratadoId())
                .cursoId(cursoCargoContratadoEntity.getCursoId())
                .anho(cursoCargoContratadoEntity.getAnho())
                .mes(cursoCargoContratadoEntity.getMes())
                .contratoId(cursoCargoContratadoEntity.getContratoId())
                .personaId(cursoCargoContratadoEntity.getPersonaId())
                .documentoId(cursoCargoContratadoEntity.getDocumentoId())
                .cargoTipoId(cursoCargoContratadoEntity.getCargoTipoId())
                .horasSemanales(cursoCargoContratadoEntity.getHorasSemanales())
                .horasTotales(cursoCargoContratadoEntity.getHorasTotales())
                .designacionTipoId(cursoCargoContratadoEntity.getDesignacionTipoId())
                .categoriaId(cursoCargoContratadoEntity.getCategoriaId())
                .cursoCargoNovedadId(cursoCargoContratadoEntity.getCursoCargoNovedadId())
                .acreditado(cursoCargoContratadoEntity.getAcreditado())
                .created(cursoCargoContratadoEntity.getCreated())
                .updated(cursoCargoContratadoEntity.getUpdated())
                .build();
    }


    public CursoCargoContratadoEntity toEntity(CursoCargoContratado domain) {
        if (domain == null) return null;
        CursoCargoContratadoEntity entity = new CursoCargoContratadoEntity();
        entity.setCursoCargoContratadoId(domain.getCursoCargoContratadoId());
        entity.setCursoId(domain.getCursoId());
        entity.setAnho(domain.getAnho());
        entity.setMes(domain.getMes());
        entity.setContratoId(domain.getContratoId());
        entity.setPersonaId(domain.getPersonaId());
        entity.setDocumentoId(domain.getDocumentoId());
        entity.setCargoTipoId(domain.getCargoTipoId());
        entity.setHorasSemanales(domain.getHorasSemanales());
        entity.setHorasTotales(domain.getHorasTotales());
        entity.setDesignacionTipoId(domain.getDesignacionTipoId());
        entity.setCategoriaId(domain.getCategoriaId());
        entity.setCursoCargoNovedadId(domain.getCursoCargoNovedadId());
        entity.setAcreditado(domain.getAcreditado());
        entity.setCreated(domain.getCreated());
        entity.setUpdated(domain.getUpdated());
        return entity;
    }
}
