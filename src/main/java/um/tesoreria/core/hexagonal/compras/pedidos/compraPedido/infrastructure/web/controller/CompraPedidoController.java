package um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.application.exception.CompraPedidoException;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.application.service.CompraPedidoService;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedido;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedidoCriteria;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.AprobarCompraPedidoRequest;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.AutorizarPresupuestoCompraPedidoRequest;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.CompraPedidoCriteriaRequest;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.CompraPedidoCotizacionesMinimasResponse;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.CompraPedidoRequest;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.CompraPedidoResponse;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.DescartarCompraPedidoRequest;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.EnviarCompraPedidoRequest;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.EstimarCompraPedidoRequest;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.RechazarCompraPedidoRequest;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.dto.RechazarPresupuestoCompraPedidoRequest;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.domain.model.CompraPedidoItemDatos;
import um.tesoreria.core.hexagonal.compras.pedidos.compraPedido.infrastructure.web.mapper.CompraPedidoDtoMapper;

import java.util.List;

/**
 * Pedido de compra. Ruta canónica única (slice nuevo).
 *
 * <p>El detalle se compone acá: la fachada del pedido maneja la cabecera y el slice de
 * ítems; la respuesta arma ambos.</p>
 */
@RestController
@RequestMapping("/api/tesoreria/core/compraPedido")
@RequiredArgsConstructor
public class CompraPedidoController {

    private final CompraPedidoService compraPedidoService;
    private final CompraPedidoDtoMapper compraPedidoDtoMapper;

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping
    public ResponseEntity<List<CompraPedidoResponse>> findAll() {
        // Sin filtros: listado completo. Los filtros opcionales van por POST /search (cuerpo),
        // evitando @RequestParam (ver CompraPedidoCriteriaRequest).
        CompraPedidoCriteria criteria = new CompraPedidoCriteria(null, null, null, null, null, null, null);
        List<CompraPedidoResponse> responses = compraPedidoService.listar(criteria).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/{compraPedidoId}")
    public ResponseEntity<CompraPedidoResponse> findById(@PathVariable Integer compraPedidoId) {
        return compraPedidoService.getById(compraPedidoId)
                .map(pedido -> ResponseEntity.ok(toResponse(pedido)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido de compra no encontrado"));
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/search")
    public ResponseEntity<List<CompraPedidoResponse>> search(@RequestBody CompraPedidoCriteriaRequest request) {
        CompraPedidoCriteria criteria = new CompraPedidoCriteria(request.getEstado(), request.getSolicitanteId(),
                request.getDependenciaId(), request.getEjercicioId(), request.getFechaDesde(),
                request.getFechaHasta(), request.getDependenciaIds());
        List<CompraPedidoResponse> responses = compraPedidoService.listar(criteria).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/numero/{numero}")
    public ResponseEntity<CompraPedidoResponse> findByNumero(@PathVariable String numero) {
        return compraPedidoService.getByNumero(numero)
                .map(pedido -> ResponseEntity.ok(toResponse(pedido)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido de compra no encontrado"));
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping
    public ResponseEntity<CompraPedidoResponse> create(@RequestBody CompraPedidoRequest request) {
        try {
            CompraPedido pedido = compraPedidoDtoMapper.toDomain(request);
            List<CompraPedidoItemDatos> items = compraPedidoDtoMapper.toItemDomain(request.getItems());
            return ResponseEntity.ok(toResponse(compraPedidoService.crear(pedido, items)));
        } catch (CompraPedidoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PutMapping("/{compraPedidoId}")
    public ResponseEntity<CompraPedidoResponse> update(@PathVariable Integer compraPedidoId,
                                                       @RequestBody CompraPedidoRequest request) {
        try {
            CompraPedido datos = compraPedidoDtoMapper.toDomain(request);
            List<CompraPedidoItemDatos> items = compraPedidoDtoMapper.toItemDomain(request.getItems());
            return ResponseEntity.ok(toResponse(compraPedidoService.actualizar(compraPedidoId, datos, items)));
        } catch (CompraPedidoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/{compraPedidoId}/enviar")
    public ResponseEntity<CompraPedidoResponse> enviar(@PathVariable Integer compraPedidoId,
                                                       @RequestBody(required = false) EnviarCompraPedidoRequest request) {
        Integer usuarioId = request == null ? null : request.getUsuarioId();
        try {
            return ResponseEntity.ok(toResponse(compraPedidoService.enviar(compraPedidoId, usuarioId)));
        } catch (CompraPedidoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/{compraPedidoId}/aprobar")
    public ResponseEntity<CompraPedidoResponse> aprobar(@PathVariable Integer compraPedidoId,
                                                        @RequestBody AprobarCompraPedidoRequest request) {
        try {
            return ResponseEntity.ok(toResponse(
                    compraPedidoService.aprobar(compraPedidoId, request.getAutorizanteId())));
        } catch (CompraPedidoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/{compraPedidoId}/rechazar")
    public ResponseEntity<CompraPedidoResponse> rechazar(@PathVariable Integer compraPedidoId,
                                                         @RequestBody RechazarCompraPedidoRequest request) {
        try {
            return ResponseEntity.ok(toResponse(compraPedidoService.rechazar(
                    compraPedidoId, request.getAutorizanteId(), request.getMotivo())));
        } catch (CompraPedidoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/{compraPedidoId}/descartar")
    public ResponseEntity<CompraPedidoResponse> descartar(@PathVariable Integer compraPedidoId,
                                                          @RequestBody DescartarCompraPedidoRequest request) {
        try {
            return ResponseEntity.ok(toResponse(compraPedidoService.descartar(
                    compraPedidoId, request.getUsuarioId(), request.getMotivo())));
        } catch (CompraPedidoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/{compraPedidoId}/estimar")
    public ResponseEntity<CompraPedidoResponse> estimar(@PathVariable Integer compraPedidoId,
                                                        @RequestBody EstimarCompraPedidoRequest request) {
        try {
            return ResponseEntity.ok(toResponse(compraPedidoService.estimar(
                    compraPedidoId, request.getMontoEstimado(), request.getFuenteEstimacion(),
                    request.getUsuarioId())));
        } catch (CompraPedidoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/{compraPedidoId}/autorizarPresupuesto")
    public ResponseEntity<CompraPedidoResponse> autorizarPresupuesto(@PathVariable Integer compraPedidoId,
                                                                     @RequestBody AutorizarPresupuestoCompraPedidoRequest request) {
        try {
            return ResponseEntity.ok(toResponse(compraPedidoService.autorizarPresupuesto(
                    compraPedidoId, request.getUsuarioId())));
        } catch (CompraPedidoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/{compraPedidoId}/rechazarPresupuesto")
    public ResponseEntity<CompraPedidoResponse> rechazarPresupuesto(@PathVariable Integer compraPedidoId,
                                                                    @RequestBody RechazarPresupuestoCompraPedidoRequest request) {
        try {
            return ResponseEntity.ok(toResponse(compraPedidoService.rechazarPresupuesto(
                    compraPedidoId, request.getUsuarioId(), request.getMotivo())));
        } catch (CompraPedidoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/{compraPedidoId}/cotizaciones-minimas")
    public ResponseEntity<CompraPedidoCotizacionesMinimasResponse> cotizacionesMinimas(
            @PathVariable Integer compraPedidoId) {
        try {
            return ResponseEntity.ok(new CompraPedidoCotizacionesMinimasResponse(
                    compraPedidoId, compraPedidoService.cotizacionesMinimas(compraPedidoId)));
        } catch (CompraPedidoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    private CompraPedidoResponse toResponse(CompraPedido pedido) {
        CompraPedidoResponse response = compraPedidoDtoMapper.toResponse(pedido);
        response.setItems(compraPedidoService.getItems(pedido.getCompraPedidoId()).stream()
                .map(compraPedidoDtoMapper::toItemResponse)
                .toList());
        return response;
    }

}
