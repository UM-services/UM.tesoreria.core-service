package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.envio.application.exception.EnvioException;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaEstado;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaFiltro;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaItem;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaPagina;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaResumen;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto.BandejaEnvioItemResponse;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto.BandejaEnvioPaginaResponse;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto.BandejaEnvioRequest;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto.BandejaEnvioResumenResponse;

import java.util.List;

@Component
public class BandejaEnvioDtoMapper {

    public EnvioBandejaFiltro toFiltro(BandejaEnvioRequest request) {
        if (request == null) {
            return EnvioBandejaFiltro.builder().build();
        }
        return EnvioBandejaFiltro.builder()
                .lectivoId(request.lectivoId())
                .facultadId(request.facultadId())
                .geograficaId(request.geograficaId())
                .estado(toEstado(request.estado()))
                .texto(request.texto())
                .page(request.page() == null ? 0 : request.page())
                .size(request.size() == null ? 0 : request.size())
                .build();
    }

    public BandejaEnvioResumenResponse toResponse(EnvioBandejaResumen resumen) {
        return new BandejaEnvioResumenResponse(
                resumen.lectivoId(),
                resumen.facultadId(),
                resumen.geograficaId(),
                resumen.total(),
                resumen.enviadas(),
                resumen.pendientes(),
                resumen.sinCorreo(),
                resumen.fallidas(),
                resumen.omitidas(),
                resumen.ultimoEnvio(),
                resumen.jobId(),
                resumen.jobEstado());
    }

    public BandejaEnvioItemResponse toResponse(EnvioBandejaItem item) {
        return new BandejaEnvioItemResponse(
                item.chequeraId(),
                item.numero(),
                item.facultadId(),
                item.tipoChequeraId(),
                item.chequeraSerieId(),
                item.geograficaId(),
                item.personaId(),
                item.documentoId(),
                item.personaNombre(),
                item.tipoChequera(),
                item.emailPersonal(),
                item.emailInstitucional(),
                item.emailPersonalValido(),
                item.emailInstitucionalValido(),
                item.estado() == null ? null : item.estado().name(),
                item.motivo(),
                item.fechaEnvio(),
                item.origen(),
                item.intentos(),
                item.ultimoError());
    }

    public BandejaEnvioPaginaResponse toResponse(EnvioBandejaPagina pagina) {
        List<BandejaEnvioItemResponse> items = pagina.items() == null ? List.of()
                : pagina.items().stream().map(this::toResponse).toList();
        return new BandejaEnvioPaginaResponse(items, pagina.page(), pagina.size(),
                pagina.totalElements(), pagina.totalPages());
    }

    private static EnvioBandejaEstado toEstado(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return EnvioBandejaEstado.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new EnvioException("ENVIO_FILTRO_INVALIDO", "Estado de bandeja inválido: " + valor);
        }
    }
}
