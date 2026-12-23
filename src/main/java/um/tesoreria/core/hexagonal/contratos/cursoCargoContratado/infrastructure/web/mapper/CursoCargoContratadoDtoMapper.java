package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.mapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.client.haberes.core.CargoTipoClient;
import um.tesoreria.core.client.haberes.core.CursoClient;
import um.tesoreria.core.exception.ContratoException;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratado;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.persistence.entity.CursoCargoContratadoEntity;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.ContratadoPersonaResponse;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoCargoContratadoRegistroResponse;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoCargoContratadoRequest;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoCargoContratadoResponse;
import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoService;

@Component
@Slf4j
@RequiredArgsConstructor
public class CursoCargoContratadoDtoMapper {

    private final CursoClient cursoClient;
    private final ContratoService contratoService;
    private final CargoTipoClient cargoTipoClient;

    public CursoCargoContratadoResponse toResponse(CursoCargoContratado cursoCargoContratado) {
        if (cursoCargoContratado == null) {
            return null;
        }
        var curso = cursoClient.findByCursoId(cursoCargoContratado.getCursoId());
        var cargoTipo = cargoTipoClient.findByCargoTipoId(cursoCargoContratado.getCargoTipoId());
        var contrato = contratoService.getContratoById(cursoCargoContratado.getContratoId())
                .orElseThrow(() -> new ContratoException(cursoCargoContratado.getContratoId()));
        var cursoCargoContratadoResponse = CursoCargoContratadoResponse.builder()
                .cursoCargoContratadoId(cursoCargoContratado.getCursoCargoContratadoId())
                .curso(curso)
                .anho(cursoCargoContratado.getAnho())
                .mes(cursoCargoContratado.getMes())
                .contrato(contrato)
                .cargoTipo(cargoTipo)
                .horasSemanales(cursoCargoContratado.getHorasSemanales())
                .horasTotales(cursoCargoContratado.getHorasTotales())
                .acreditado(cursoCargoContratado.getAcreditado())
                .build();
        log.debug("CursoCargoContratadoResponse: {}", cursoCargoContratadoResponse.jsonify());
        return cursoCargoContratadoResponse;
    }


    public CursoCargoContratadoRegistroResponse toRegistroResponse(CursoCargoContratadoEntity entity) {
        if (entity == null) {
            return null;
        }
        ContratadoPersonaResponse contratadoPersona = null;
        if (entity.getContratadoPersona() != null) {
            var persona = entity.getContratadoPersona();
            contratadoPersona = ContratadoPersonaResponse.builder()
                    .uniqueId(persona.getUniqueId())
                    .personaId(persona.getPersonaId())
                    .documentoId(persona.getDocumentoId())
                    .apellido(persona.getApellido())
                    .nombre(persona.getNombre())
                    .cuit(persona.getCuit())
                    .build();
        }
        return CursoCargoContratadoRegistroResponse.builder()
                .cursoCargoContratadoId(entity.getCursoCargoContratadoId())
                .cursoId(entity.getCursoId())
                .anho(entity.getAnho())
                .mes(entity.getMes())
                .contratoId(entity.getContratoId())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .cargoTipoId(entity.getCargoTipoId())
                .horasSemanales(entity.getHorasSemanales())
                .horasTotales(entity.getHorasTotales())
                .designacionTipoId(entity.getDesignacionTipoId())
                .categoriaId(entity.getCategoriaId())
                .cursoCargoNovedadId(entity.getCursoCargoNovedadId())
                .acreditado(entity.getAcreditado())
                .contratadoPersona(contratadoPersona)
                .created(entity.getCreated())
                .periodo(entity.getPeriodo())
                .updated(entity.getUpdated())
                .build();
    }

    public CursoCargoContratadoEntity toEntity(CursoCargoContratadoRequest request) {
        if (request == null) {
            return null;
        }
        CursoCargoContratadoEntity entity = new CursoCargoContratadoEntity();
        entity.setCursoCargoContratadoId(request.getCursoCargoContratadoId());
        entity.setCursoId(request.getCursoId());
        if (request.getAnho() != null) entity.setAnho(request.getAnho());
        if (request.getMes() != null) entity.setMes(request.getMes());
        entity.setContratoId(request.getContratoId());
        entity.setPersonaId(request.getPersonaId());
        entity.setDocumentoId(request.getDocumentoId());
        entity.setCargoTipoId(request.getCargoTipoId());
        if (request.getHorasSemanales() != null) entity.setHorasSemanales(request.getHorasSemanales());
        if (request.getHorasTotales() != null) entity.setHorasTotales(request.getHorasTotales());
        entity.setDesignacionTipoId(request.getDesignacionTipoId());
        entity.setCategoriaId(request.getCategoriaId());
        entity.setCursoCargoNovedadId(request.getCursoCargoNovedadId());
        if (request.getAcreditado() != null) entity.setAcreditado(request.getAcreditado());
        entity.setCreated(request.getCreated());
        entity.setUpdated(request.getUpdated());
        return entity;
    }
}
