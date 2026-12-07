package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetalle;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetalleFiltro;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetallePage;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaFiltro;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJob;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaPersonaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaDetallePageResponse;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaDetalleRequest;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaDetalleResponse;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaJobResponse;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaMasivaRequest;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaPersonaResponse;

@Component
public class PoliticaArancelariaMasivaDtoMapper {

    public PoliticaArancelariaFiltro toFiltro(PoliticaArancelariaMasivaRequest request) {
        if (request == null) {
            return new PoliticaArancelariaFiltro();
        }
        return PoliticaArancelariaFiltro.builder()
                .lectivoId(request.lectivoId())
                .facultadId(request.facultadId())
                .geograficaId(request.geograficaId())
                .dryRun(request.dryRun())
                .build();
    }

    public PoliticaArancelariaDetalleFiltro toFiltro(PoliticaArancelariaDetalleRequest request) {
        if (request == null) {
            return PoliticaArancelariaDetalleFiltro.first();
        }
        return new PoliticaArancelariaDetalleFiltro(request.estado(), request.afterDetalleId(), request.size());
    }

    public PoliticaArancelariaPersonaResponse toResponse(PoliticaArancelariaPersonaResultado resultado) {
        return PoliticaArancelariaPersonaResponse.builder()
                .personaId(resultado.getPersonaId())
                .documentoId(resultado.getDocumentoId())
                .dryRun(resultado.isDryRun())
                .cuotasEvaluadas(resultado.getCuotasEvaluadas())
                .cuotasActualizadas(resultado.getCuotasActualizadas())
                .cuotasOmitidas(resultado.getCuotasOmitidas())
                .cuotasError(resultado.getCuotasError())
                .seriesOmitidas(resultado.getSeriesOmitidas())
                .importe3Incremento(resultado.getImporte3Incremento())
                .detalles(resultado.getDetalles().stream().map(this::toResponse).toList())
                .build();
    }

    public PoliticaArancelariaDetalleResponse toResponse(PoliticaArancelariaResultado item) {
        return PoliticaArancelariaDetalleResponse.builder()
                .chequeraCuotaId(item.getChequeraCuotaId())
                .cuotaKey(item.getCuotaKey())
                .documentoId(item.getDocumentoId())
                .facultadId(item.getFacultadId())
                .tipoChequeraId(item.getTipoChequeraId())
                .chequeraSerieId(item.getChequeraSerieId())
                .productoId(item.getProductoId())
                .alternativaId(item.getAlternativaId())
                .cuotaId(item.getCuotaId())
                .mes(item.getMes())
                .anho(item.getAnho())
                .estado(item.getEstado())
                .motivo(item.getMotivo())
                .importe3Antes(item.getImporte3Antes())
                .importe3Despues(item.getImporte3Despues())
                .vencimiento3Antes(item.getVencimiento3Antes())
                .vencimiento3Despues(item.getVencimiento3Despues())
                .manualAntes(item.getManualAntes())
                .manualDespues(item.getManualDespues())
                .referenciaKey(item.getReferenciaKey())
                .regla(item.getRegla())
                .valorReferencia(item.getValorReferencia())
                .codigoBarras(item.getCodigoBarras())
                .build();
    }

    public PoliticaArancelariaJobResponse toResponse(PoliticaArancelariaJob job) {
        return PoliticaArancelariaJobResponse.builder()
                .jobId(job.getJobId())
                .lectivoId(job.getLectivoId())
                .facultadId(job.getFacultadId())
                .geograficaId(job.getGeograficaId())
                .estado(job.getEstado())
                .dryRun(job.isDryRun())
                .plazoDias(job.getPlazoDias())
                .alcanceImportes(job.getAlcanceImportes())
                .usarReferencia(job.isUsarReferencia())
                .marcarManual(job.isMarcarManual())
                .totalTareas(job.getTotalTareas())
                .tareasOk(job.getTareasOk())
                .tareasOmitidas(job.getTareasOmitidas())
                .tareasError(job.getTareasError())
                .tareasPendientes(job.getTareasPendientes())
                .cuotasEvaluadas(job.getCuotasEvaluadas())
                .cuotasActualizadas(job.getCuotasActualizadas())
                .cuotasOmitidas(job.getCuotasOmitidas())
                .cuotasError(job.getCuotasError())
                .importe3Incremento(job.getImporte3Incremento())
                .usuarioId(job.getUsuarioId())
                .usuarioLogin(job.getUsuarioLogin())
                .heartbeat(job.getHeartbeat())
                .iniciado(job.getIniciado())
                .finalizado(job.getFinalizado())
                .mensaje(job.getMensaje())
                .ultimaPersonaId(job.getUltimaPersonaId())
                .build();
    }

    public PoliticaArancelariaDetalleResponse toResponse(PoliticaArancelariaDetalle item) {
        return PoliticaArancelariaDetalleResponse.builder()
                .detalleId(item.getDetalleId())
                .tareaId(item.getTareaId())
                .chequeraCuotaId(item.getChequeraCuotaId())
                .cuotaKey(item.getCuotaKey())
                .personaId(item.getPersonaId())
                .documentoId(item.getDocumentoId())
                .estado(item.getEstado())
                .motivo(item.getMotivo())
                .importe3Antes(item.getImporte3Antes())
                .importe3Despues(item.getImporte3Despues())
                .vencimiento3Antes(item.getVencimiento3Antes())
                .vencimiento3Despues(item.getVencimiento3Despues())
                .manualAntes(item.getManualAntes())
                .manualDespues(item.getManualDespues())
                .referenciaKey(item.getReferenciaKey())
                .regla(item.getRegla())
                .valorReferencia(item.getValorReferencia())
                .created(item.getCreated())
                .build();
    }

    public PoliticaArancelariaDetallePageResponse toResponse(PoliticaArancelariaDetallePage page) {
        return PoliticaArancelariaDetallePageResponse.builder()
                .items(page.items().stream().map(this::toResponse).toList())
                .hasMore(page.hasMore())
                .nextAfterDetalleId(page.nextAfterDetalleId())
                .build();
    }
}
