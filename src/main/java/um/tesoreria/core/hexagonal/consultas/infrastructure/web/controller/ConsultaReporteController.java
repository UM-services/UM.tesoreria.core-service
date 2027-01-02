package um.tesoreria.core.hexagonal.consultas.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.consultas.application.service.ConsultaReporteXlsxService;
import um.tesoreria.core.hexagonal.consultas.domain.model.ConsultaReporte;
import um.tesoreria.core.hexagonal.consultas.domain.ports.in.ChequerasConsultasUseCase;
import um.tesoreria.core.hexagonal.consultas.domain.ports.in.DeudoresPeriodoUseCase;
import um.tesoreria.core.hexagonal.consultas.domain.ports.in.MorosidadUseCase;

import java.io.FileNotFoundException;

import static um.tesoreria.core.util.Tool.generateFile;

@RestController
@RequestMapping("/api/tesoreria/core/consultas")
@RequiredArgsConstructor
public class ConsultaReporteController {

    private final MorosidadUseCase morosidadUseCase;
    private final ChequerasConsultasUseCase chequerasConsultasUseCase;
    private final DeudoresPeriodoUseCase deudoresPeriodoUseCase;
    private final ConsultaReporteXlsxService xlsxService;
    private final SedeAccessValidator sedeAccessValidator;

    @GetMapping("/morosidad/mensual/{facultadId}/{lectivoId}/{anho}/{mes}/{plazo}")
    @RequierePermiso(value = "chequeras.consultas.morosidad", permitirServicio = true)
    public ResponseEntity<ConsultaReporte> morosidadMensual(@PathVariable Integer facultadId,
                                                            @PathVariable Integer lectivoId,
                                                            @PathVariable Integer anho,
                                                            @PathVariable Integer mes,
                                                            @PathVariable Integer plazo) {
        return ResponseEntity.ok(morosidadUseCase.mensual(facultadId, lectivoId, anho, mes, plazo));
    }

    @GetMapping("/morosidad/mensual/{facultadId}/{lectivoId}/{anho}/{mes}/{plazo}/xlsx")
    @RequierePermiso(value = "chequeras.consultas.morosidad", permitirServicio = true)
    public ResponseEntity<Resource> morosidadMensualXlsx(@PathVariable Integer facultadId,
                                                         @PathVariable Integer lectivoId,
                                                         @PathVariable Integer anho,
                                                         @PathVariable Integer mes,
                                                         @PathVariable Integer plazo) throws FileNotFoundException {
        var reporte = morosidadUseCase.mensual(facultadId, lectivoId, anho, mes, plazo);
        return generateFile(xlsxService.generar(reporte, "morosidad-mensual"), "morosidad-mensual.xlsx");
    }

    @GetMapping("/morosidad/global/{facultadId}/{lectivoId}/{plazo}")
    @RequierePermiso(value = "chequeras.consultas.morosidad", permitirServicio = true)
    public ResponseEntity<ConsultaReporte> morosidadGlobal(@PathVariable Integer facultadId,
                                                           @PathVariable Integer lectivoId,
                                                           @PathVariable Integer plazo) {
        return ResponseEntity.ok(morosidadUseCase.global(facultadId, lectivoId, plazo));
    }

    @GetMapping("/morosidad/global/{facultadId}/{lectivoId}/{plazo}/xlsx")
    @RequierePermiso(value = "chequeras.consultas.morosidad", permitirServicio = true)
    public ResponseEntity<Resource> morosidadGlobalXlsx(@PathVariable Integer facultadId,
                                                        @PathVariable Integer lectivoId,
                                                        @PathVariable Integer plazo) throws FileNotFoundException {
        var reporte = morosidadUseCase.global(facultadId, lectivoId, plazo);
        return generateFile(xlsxService.generar(reporte, "morosidad-global"), "morosidad-global.xlsx");
    }

    @GetMapping("/chequeras/carrera/{lectivoId}/{geograficaId}")
    @RequierePermiso(value = "chequeras.consultas.porCarrera", permitirServicio = true)
    public ResponseEntity<ConsultaReporte> chequerasCarrera(
            @PathVariable Integer lectivoId, @PathVariable Integer geograficaId,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        sedeAccessValidator.validarGeografica(userId, geograficaId);
        return ResponseEntity.ok(chequerasConsultasUseCase.carrera(lectivoId, geograficaId));
    }

    @GetMapping("/chequeras/carrera/{lectivoId}/{geograficaId}/xlsx")
    @RequierePermiso(value = "chequeras.consultas.porCarrera", permitirServicio = true)
    public ResponseEntity<Resource> chequerasCarreraXlsx(
            @PathVariable Integer lectivoId, @PathVariable Integer geograficaId,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId)
            throws FileNotFoundException {
        sedeAccessValidator.validarGeografica(userId, geograficaId);
        var reporte = chequerasConsultasUseCase.carrera(lectivoId, geograficaId);
        return generateFile(xlsxService.generar(reporte, "chequeras-carrera"), "chequeras-carrera.xlsx");
    }

    @GetMapping("/chequeras/bajas-carrera/{lectivoId}/{geograficaId}")
    @RequierePermiso(value = "chequeras.consultas.bajasCarrera", permitirServicio = true)
    public ResponseEntity<ConsultaReporte> bajasCarrera(
            @PathVariable Integer lectivoId, @PathVariable Integer geograficaId,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        sedeAccessValidator.validarGeografica(userId, geograficaId);
        return ResponseEntity.ok(chequerasConsultasUseCase.bajasCarrera(lectivoId, geograficaId));
    }

    @GetMapping("/chequeras/bajas-carrera/{lectivoId}/{geograficaId}/xlsx")
    @RequierePermiso(value = "chequeras.consultas.bajasCarrera", permitirServicio = true)
    public ResponseEntity<Resource> bajasCarreraXlsx(
            @PathVariable Integer lectivoId, @PathVariable Integer geograficaId,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId)
            throws FileNotFoundException {
        sedeAccessValidator.validarGeografica(userId, geograficaId);
        var reporte = chequerasConsultasUseCase.bajasCarrera(lectivoId, geograficaId);
        return generateFile(xlsxService.generar(reporte, "bajas-carrera"), "bajas-carrera.xlsx");
    }

    @GetMapping("/chequeras/curso/{lectivoId}")
    @RequierePermiso(value = "chequeras.consultas.porCurso", permitirServicio = true)
    public ResponseEntity<ConsultaReporte> chequerasCurso(@PathVariable Integer lectivoId) {
        return ResponseEntity.ok(chequerasConsultasUseCase.curso(lectivoId));
    }

    @GetMapping("/chequeras/curso/{lectivoId}/xlsx")
    @RequierePermiso(value = "chequeras.consultas.porCurso", permitirServicio = true)
    public ResponseEntity<Resource> chequerasCursoXlsx(@PathVariable Integer lectivoId)
            throws FileNotFoundException {
        var reporte = chequerasConsultasUseCase.curso(lectivoId);
        return generateFile(xlsxService.generar(reporte, "chequeras-curso"), "chequeras-curso.xlsx");
    }

    @GetMapping("/deudores/periodo/{anho}/{mes}/{geograficaId}/{detalle}")
    @RequierePermiso(value = "chequeras.consultas.deudoresPeriodo", permitirServicio = true)
    public ResponseEntity<ConsultaReporte> deudoresPeriodo(
            @PathVariable Integer anho, @PathVariable Integer mes, @PathVariable Integer geograficaId,
            @PathVariable Boolean detalle,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        sedeAccessValidator.validarGeografica(userId, geograficaId);
        return ResponseEntity.ok(deudoresPeriodoUseCase.generar(anho, mes, geograficaId, detalle));
    }

    @GetMapping("/deudores/periodo/{anho}/{mes}/{geograficaId}/{detalle}/xlsx")
    @RequierePermiso(value = "chequeras.consultas.deudoresPeriodo", permitirServicio = true)
    public ResponseEntity<Resource> deudoresPeriodoXlsx(
            @PathVariable Integer anho, @PathVariable Integer mes, @PathVariable Integer geograficaId,
            @PathVariable Boolean detalle,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId)
            throws FileNotFoundException {
        sedeAccessValidator.validarGeografica(userId, geograficaId);
        var reporte = deudoresPeriodoUseCase.generar(anho, mes, geograficaId, detalle);
        return generateFile(xlsxService.generar(reporte, "deudores-periodo"), "deudores-periodo.xlsx");
    }

}
