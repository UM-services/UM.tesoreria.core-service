package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.mapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.GetAllContratadoPersonaUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.GetContratoByIdUseCase;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.exception.ContratoNoEncontradoException;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratado;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratadoContrato;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratadoFacultadResumen;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratadoGeograficaResumen;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratadoPersonaResumen;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.out.CatalogoHaberesPort;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.ContratadoPersonaResponse;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoCargoContratadoRegistroResponse;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoCargoContratadoRequest;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoCargoContratadoResponse;

@Component
@Slf4j
@RequiredArgsConstructor
public class CursoCargoContratadoDtoMapper {

    private final CatalogoHaberesPort catalogoHaberesPort;
    private final GetContratoByIdUseCase getContratoByIdUseCase;
    private final GetAllContratadoPersonaUseCase getAllContratadoPersonaUseCase;

    public CursoCargoContratadoResponse toResponse(CursoCargoContratado cursoCargoContratado) {
        if (cursoCargoContratado == null) {
            return null;
        }
        var curso = catalogoHaberesPort.findByCursoId(cursoCargoContratado.getCursoId());
        var cargoTipo = catalogoHaberesPort.findByCargoTipoId(cursoCargoContratado.getCargoTipoId());
        var contrato = getContratoByIdUseCase.getContratoById(cursoCargoContratado.getContratoId())
                .map(c -> CursoCargoContratadoContrato.builder()
                        .contratoId(c.getContratoId())
                        .personaId(c.getPersonaId())
                        .documentoId(c.getDocumentoId())
                        .desde(c.getDesde())
                        .facultadId(c.getFacultadId())
                        .planId(c.getPlanId())
                        .materiaId(c.getMateriaId())
                        .geograficaId(c.getGeograficaId())
                        .cargoMateriaId(c.getCargoMateriaId())
                        .primerVencimiento(c.getPrimerVencimiento())
                        .cargo(c.getCargo())
                        .montoFijo(c.getMontoFijo())
                        .canonMensual(c.getCanonMensual())
                        .canonMensualSinAjuste(c.getCanonMensualSinAjuste())
                        .hasta(c.getHasta())
                        .canonMensualLetras(c.getCanonMensualLetras())
                        .canonTotal(c.getCanonTotal())
                        .canonTotalLetras(c.getCanonTotalLetras())
                        .meses(c.getMeses())
                        .mesesLetras(c.getMesesLetras())
                        .ajuste(c.getAjuste())
                        .persona(c.getPersona() == null ? null : new CursoCargoContratadoPersonaResumen(
                                c.getPersona().getPersonaId(), c.getPersona().getApellido(),
                                c.getPersona().getNombre(), c.getPersona().getCuit()))
                        .facultad(c.getFacultad() == null ? null
                                : new CursoCargoContratadoFacultadResumen(c.getFacultad().getNombre()))
                        .geografica(c.getGeografica() == null ? null
                                : new CursoCargoContratadoGeograficaResumen(c.getGeografica().getNombre()))
                        .build())
                .orElseThrow(() -> new ContratoNoEncontradoException(cursoCargoContratado.getContratoId()));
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
        log.debug("CursoCargoContratadoResponse: {}", cursoCargoContratadoResponse);
        return cursoCargoContratadoResponse;
    }


    public CursoCargoContratadoRegistroResponse toRegistroResponse(CursoCargoContratado cargo) {
        if (cargo == null) {
            return null;
        }
        ContratadoPersonaResponse contratadoPersona = null;
        if (getAllContratadoPersonaUseCase != null && cargo.getPersonaId() != null
                && cargo.getDocumentoId() != null) {
            contratadoPersona = getAllContratadoPersonaUseCase
                    .findByPersonaIdAndDocumentoId(cargo.getPersonaId(), cargo.getDocumentoId())
                    .map(persona -> ContratadoPersonaResponse.builder()
                            .uniqueId(persona.getUniqueId())
                            .personaId(persona.getPersonaId())
                            .documentoId(persona.getDocumentoId())
                            .apellido(persona.getApellido())
                            .nombre(persona.getNombre())
                            .cuit(persona.getCuit())
                            .build())
                    .orElse(null);
        }
        return CursoCargoContratadoRegistroResponse.builder()
                .cursoCargoContratadoId(cargo.getCursoCargoContratadoId())
                .cursoId(cargo.getCursoId())
                .anho(cargo.getAnho())
                .mes(cargo.getMes())
                .contratoId(cargo.getContratoId())
                .personaId(cargo.getPersonaId())
                .documentoId(cargo.getDocumentoId())
                .cargoTipoId(cargo.getCargoTipoId())
                .horasSemanales(cargo.getHorasSemanales())
                .horasTotales(cargo.getHorasTotales())
                .designacionTipoId(cargo.getDesignacionTipoId())
                .categoriaId(cargo.getCategoriaId())
                .cursoCargoNovedadId(cargo.getCursoCargoNovedadId())
                .acreditado(cargo.getAcreditado())
                .contratadoPersona(contratadoPersona)
                .created(cargo.getCreated())
                .periodo(cargo.periodo())
                .updated(cargo.getUpdated())
                .build();
    }

    public CursoCargoContratado toDomain(CursoCargoContratadoRequest request) {
        if (request == null) {
            return null;
        }
        return CursoCargoContratado.builder()
                .cursoCargoContratadoId(request.getCursoCargoContratadoId())
                .cursoId(request.getCursoId())
                .anho(request.getAnho() != null ? request.getAnho() : 0)
                .mes(request.getMes() != null ? request.getMes() : 0)
                .contratoId(request.getContratoId())
                .personaId(request.getPersonaId())
                .documentoId(request.getDocumentoId())
                .cargoTipoId(request.getCargoTipoId())
                .horasSemanales(request.getHorasSemanales() != null ? request.getHorasSemanales()
                        : java.math.BigDecimal.ZERO)
                .horasTotales(request.getHorasTotales() != null ? request.getHorasTotales()
                        : java.math.BigDecimal.ZERO)
                .designacionTipoId(request.getDesignacionTipoId())
                .categoriaId(request.getCategoriaId())
                .cursoCargoNovedadId(request.getCursoCargoNovedadId())
                .acreditado(request.getAcreditado() != null ? request.getAcreditado() : (byte) 0)
                .created(request.getCreated())
                .updated(request.getUpdated())
                .build();
    }
}
