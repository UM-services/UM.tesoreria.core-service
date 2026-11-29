package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.FiltroProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ParAlcance;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequera;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequeraDetalle;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoOrigen;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.dto.ProcesoDetalleResponse;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.dto.ProcesoRequest;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.dto.ProcesoResponse;

import java.util.List;

@Component
public class ProcesoDtoMapper {

    public FiltroProceso toFiltro(ProcesoRequest request) {
        List<ParAlcance> pares = request.pares() == null ? null
                : request.pares().stream()
                .filter(par -> par != null)
                .map(par -> new ParAlcance(par.facultadId(), par.geograficaId()))
                .toList();
        return FiltroProceso.builder()
                .lectivoId(request.lectivoId())
                .pares(pares)
                .claseChequeraId(request.claseChequeraId())
                .soloNoEnviadas(!Boolean.FALSE.equals(request.soloNoEnviadas()))
                .codigoBarras(Boolean.TRUE.equals(request.codigoBarras()))
                .origen(origen(request.origen()))
                .build();
    }

    public ProcesoResponse toResponse(ProcesoChequera proceso) {
        return new ProcesoResponse(
                proceso.getProcesoId(),
                proceso.getLectivoId(),
                proceso.getFacultadId(),
                proceso.getGeograficaId(),
                proceso.getClaseChequeraId(),
                proceso.getOrigen() == null ? null : proceso.getOrigen().name(),
                proceso.isSoloNoEnviadas(),
                proceso.isCodigoBarras(),
                proceso.getEstado() == null ? null : proceso.getEstado().name(),
                proceso.getJobEmisionId(),
                proceso.getJobDebitosId(),
                proceso.getJobMailingId(),
                proceso.getTotalBorradores(),
                proceso.getEmitidasOk(),
                proceso.getEmitidasOmitidas(),
                proceso.getEmitidasError(),
                proceso.getDebitosOk(),
                proceso.getDebitosError(),
                proceso.getEnviadasOk(),
                proceso.getEnviadasOmitidas(),
                proceso.getEnviadasError(),
                proceso.getUsuarioId(),
                proceso.getUsuarioLogin(),
                proceso.getIniciado(),
                proceso.getFinalizado(),
                proceso.getMensaje());
    }

    public ProcesoDetalleResponse toResponse(ProcesoChequeraDetalle detalle) {
        return new ProcesoDetalleResponse(
                toResponse(detalle.getProceso()),
                detalle.getEstadoEmision(),
                detalle.getEstadoDebitos(),
                detalle.getEstadoMailing());
    }

    private static ProcesoOrigen origen(String origen) {
        if (origen == null || origen.isBlank()) {
            return ProcesoOrigen.ENVIO;
        }
        try {
            return ProcesoOrigen.valueOf(origen.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ProcesoOrigen.ENVIO;
        }
    }
}
