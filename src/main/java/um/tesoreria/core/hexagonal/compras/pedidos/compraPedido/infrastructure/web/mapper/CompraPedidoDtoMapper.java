package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedido;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedidoItemDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.CompraPedidoItemRequest;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.CompraPedidoItemResponse;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.CompraPedidoRequest;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.CompraPedidoResponse;

import java.util.List;

@Component
public class CompraPedidoDtoMapper {

    public CompraPedido toDomain(CompraPedidoRequest request) {
        if (request == null) return null;
        return CompraPedido.builder()
                .ejercicioId(request.getEjercicioId())
                .solicitanteId(request.getSolicitanteId())
                .dependenciaId(request.getDependenciaId())
                .facultadId(request.getFacultadId())
                .geograficaId(request.getGeograficaId())
                .necesidad(request.getNecesidad())
                .fechaRequerida(request.getFechaRequerida())
                .urgente(request.getUrgente())
                .urgenciaMotivo(request.getUrgenciaMotivo())
                .montoConocido(request.getMontoConocido())
                .montoEstimado(request.getMontoEstimado())
                .fuenteEstimacion(request.getFuenteEstimacion())
                .build();
    }

    public CompraPedidoItemDatos toItemDomain(CompraPedidoItemRequest request) {
        if (request == null) return null;
        return CompraPedidoItemDatos.builder()
                .orden(request.getOrden())
                .cantidad(request.getCantidad())
                .unidad(request.getUnidad())
                .descripcion(request.getDescripcion())
                .especificaciones(request.getEspecificaciones())
                .referenciaWeb(request.getReferenciaWeb())
                .build();
    }

    public List<CompraPedidoItemDatos> toItemDomain(List<CompraPedidoItemRequest> requests) {
        if (requests == null) return List.of();
        return requests.stream().map(this::toItemDomain).toList();
    }

    public CompraPedidoItemResponse toItemResponse(CompraPedidoItemDatos domain) {
        if (domain == null) return null;
        return CompraPedidoItemResponse.builder()
                .compraPedidoItemId(domain.getCompraPedidoItemId())
                .compraPedidoId(domain.getCompraPedidoId())
                .orden(domain.getOrden())
                .cantidad(domain.getCantidad())
                .unidad(domain.getUnidad())
                .descripcion(domain.getDescripcion())
                .especificaciones(domain.getEspecificaciones())
                .referenciaWeb(domain.getReferenciaWeb())
                .build();
    }

    public CompraPedidoResponse toResponse(CompraPedido domain) {
        if (domain == null) return null;
        return CompraPedidoResponse.builder()
                .compraPedidoId(domain.getCompraPedidoId())
                .numero(domain.getNumero())
                .ejercicioId(domain.getEjercicioId())
                .fecha(domain.getFecha())
                .estado(domain.getEstado() != null ? domain.getEstado().name() : null)
                .autorizanteId(domain.getAutorizanteId())
                .solicitanteId(domain.getSolicitanteId())
                .dependenciaId(domain.getDependenciaId())
                .facultadId(domain.getFacultadId())
                .geograficaId(domain.getGeograficaId())
                .necesidad(domain.getNecesidad())
                .fechaRequerida(domain.getFechaRequerida())
                .urgente(domain.getUrgente())
                .urgenciaMotivo(domain.getUrgenciaMotivo())
                .montoConocido(domain.getMontoConocido())
                .montoEstimado(domain.getMontoEstimado())
                .fuenteEstimacion(domain.getFuenteEstimacion())
                .cantidadCotizacionesMinima(domain.getCantidadCotizacionesMinima())
                .fechaEnvio(domain.getFechaEnvio())
                .rechazoMotivo(domain.getRechazoMotivo())
                .descartadoMotivo(domain.getDescartadoMotivo())
                .build();
    }

}
