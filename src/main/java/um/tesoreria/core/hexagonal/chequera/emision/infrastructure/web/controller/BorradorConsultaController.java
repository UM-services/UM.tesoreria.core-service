package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.chequera.emision.application.service.BorradorConsultaService;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.ListarBorradoresSedeUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.ResumenBorradoresLectivoUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.dto.BorradorListadoItemResponse;
import um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.dto.BorradorListadoRequest;
import um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.dto.BorradorListadoResponse;
import um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.dto.BorradorResponse;
import um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.dto.FacultadSedeBorradorResponse;
import um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.mapper.EmisionDtoMapper;

import java.util.List;

/**
 * Consultas de borradores para la exportación por facultad y sede.
 *
 * <p>Sin {@code @RequierePermiso}: las consume {@code tesoreria-report} servicio-a-servicio, igual
 * que {@code /borradores/{id}/impresion}. El gating lo hace la pantalla con
 * {@code chequeras.consultas.detalleCuotasBorrador}.</p>
 */
@RestController
@RequestMapping("/api/tesoreria/core/emision/chequera/borradores")
@RequiredArgsConstructor
public class BorradorConsultaController {

    private final ResumenBorradoresLectivoUseCase resumenBorradoresLectivoUseCase;
    private final ListarBorradoresSedeUseCase listarBorradoresSedeUseCase;
    private final BorradorConsultaService borradorConsultaService;
    private final EmisionDtoMapper mapper;

    /**
     * Listado liviano paginado de borradores abiertos («Borradores abiertos»). No trae cuotas: la
     * pantalla lista cientos de borradores.
     */
    @PostMapping("/listado")
    @RequierePermiso(value = "chequeras.emision.individual", permitirServicio = true)
    public ResponseEntity<BorradorListadoResponse> listado(@RequestBody BorradorListadoRequest request) {
        var pagina = borradorConsultaService.listar(request.lectivoId(), request.facultadId(),
                request.geograficaId(), request.page(), request.size());
        return ResponseEntity.ok(BorradorListadoResponse.builder()
                .items(pagina.items().stream()
                        .map(item -> new BorradorListadoItemResponse(
                                item.borradorId(), item.estado(), item.personaId(), item.documentoId(),
                                item.personaApellido(), item.personaNombre(), item.facultadId(),
                                item.facultadNombre(), item.geograficaId(), item.geograficaNombre(),
                                item.tipoChequeraId(), item.tipoChequeraNombre(), item.lectivoId(),
                                item.lectivoNombre(), item.alternativaId(), item.arancelTipoId(),
                                item.chequeraSerieId(), item.totalBorrador(), item.usuarioId(),
                                item.usuarioNombre(), item.createdAt(), item.updatedAt()))
                        .toList())
                .total(pagina.total())
                .page(pagina.page())
                .size(pagina.size())
                .build());
    }

    /**
     * Cantidad de borradores abiertos de una facultad y sede. La usa la pantalla de envío masivo
     * para mostrar cuántas chequeras se pueden generar antes de capturar correos o enviar.
     */
    @GetMapping("/count/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}")
    @RequierePermiso(value = "chequeras.envio.consultar", permitirServicio = true)
    public ResponseEntity<Long> contar(@PathVariable Integer facultadId,
                                       @PathVariable Integer lectivoId,
                                       @PathVariable Integer geograficaId) {
        return ResponseEntity.ok(borradorConsultaService.contar(facultadId, lectivoId, geograficaId));
    }

    @GetMapping("/resumen/lectivo/{lectivoId}")
    public ResponseEntity<List<FacultadSedeBorradorResponse>> resumenLectivo(
            @PathVariable Integer lectivoId) {
        return ResponseEntity.ok(resumenBorradoresLectivoUseCase.resumenLectivo(lectivoId).stream()
                .map(item -> new FacultadSedeBorradorResponse(item.facultadId(), item.facultadNombre(),
                        item.geograficaId(), item.geograficaNombre(), item.cantidad()))
                .toList());
    }

    @GetMapping("/sede/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}")
    public ResponseEntity<List<BorradorResponse>> listarPorSede(@PathVariable Integer facultadId,
                                                                @PathVariable Integer lectivoId,
                                                                @PathVariable Integer geograficaId) {
        return ResponseEntity.ok(listarBorradoresSedeUseCase.listar(facultadId, lectivoId, geograficaId).stream()
                .map(mapper::toResponse).toList());
    }
}
