package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoAcreditacionService;
import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoRioService;
import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratoToolService;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoAcreditacion;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFactura;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoAcreditacionResponse;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoAjusteRequest;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoAjusteResponse;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoFacturaRequest;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoToolRequest;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.mapper.ContratoFacturaDtoMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@RestController
@RequestMapping({"/contratotool", "/api/core/contratotool", "/api/tesoreria/core/contratotool"})
@RequiredArgsConstructor
public class ContratoToolController {

    private final ContratoToolService service;
    private final ContratoRioService rioService;
    private final ContratoAcreditacionService acreditacionService;
    private final ContratoFacturaDtoMapper facturaMapper;

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @PostMapping("/addfactura")
    public ResponseEntity<Boolean> addFactura(@RequestBody ContratoFacturaRequest request) {
        return ResponseEntity.ok(service.addFactura(facturaMapper.toDomain(request)));
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @DeleteMapping("/deletefactura/{contratofacturaId}")
    public ResponseEntity<Boolean> deleteFactura(@PathVariable Long contratofacturaId) {
        return ResponseEntity.ok(service.deleteFactura(contratofacturaId));
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @DeleteMapping("/deletecontrato/{contratoId}")
    public ResponseEntity<Boolean> deleteContrato(@PathVariable Long contratoId) {
        return ResponseEntity.ok(service.deleteContrato(contratoId));
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/depuracontrato/{contratoId}")
    public ResponseEntity<Boolean> depuraContrato(@PathVariable Long contratoId) {
        return ResponseEntity.ok(service.depuraContrato(contratoId));
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @PostMapping("/savecontrato")
    public ResponseEntity<Boolean> saveContrato(@RequestBody ContratoToolRequest request) {
        Contrato contrato = Contrato.builder().contratoId(request.getContratoId())
                .personaId(request.getPersonaId()).documentoId(request.getDocumentoId())
                .desde(request.getDesde()).facultadId(request.getFacultadId()).planId(request.getPlanId())
                .materiaId(request.getMateriaId()).geograficaId(request.getGeograficaId())
                .cargoMateriaId(request.getCargoMateriaId()).primerVencimiento(request.getPrimerVencimiento())
                .cargo(request.getCargo()).montoFijo(request.getMontoFijo())
                .canonMensual(request.getCanonMensual())
                .canonMensualSinAjuste(request.getCanonMensualSinAjuste()).hasta(request.getHasta())
                .canonMensualLetras(request.getCanonMensualLetras()).canonTotal(request.getCanonTotal())
                .canonTotalLetras(request.getCanonTotalLetras()).meses(request.getMeses())
                .mesesLetras(request.getMesesLetras()).ajuste(request.getAjuste()).build();
        return ResponseEntity.ok(service.saveContrato(contrato));
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/anulaenvio/{fecha}/{envio}")
    public ResponseEntity<Boolean> anulaEnvio(
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime fecha,
            @PathVariable Integer envio) {
        return ResponseEntity.ok(service.anulaEnvio(fecha, envio));
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/reset/marca/temporal/{contratoId}")
    public ResponseEntity<Boolean> resetMarcaTemporal(@PathVariable Long contratoId) {
        return ResponseEntity.ok(service.resetMarcaTemporal(contratoId));
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/savecurso/{cursoId}/{contratoId}/{cargotipoId}/{horasSemanales}")
    public ResponseEntity<Boolean> saveCurso(@PathVariable Long cursoId, @PathVariable Long contratoId,
            @PathVariable Integer cargotipoId, @PathVariable BigDecimal horasSemanales) {
        return ResponseEntity.ok(service.saveCurso(cursoId, contratoId, cargotipoId, horasSemanales));
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @DeleteMapping("deleteCurso/{cursoCargoContratadoId}")
    public ResponseEntity<Void> deleteCurso(@PathVariable Long cursoCargoContratadoId) {
        service.deleteCurso(cursoCargoContratadoId);
        return ResponseEntity.noContent().build();
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/generatecurso/{anho}/{mes}")
    public ResponseEntity<Void> generateCurso(@PathVariable Integer anho, @PathVariable Integer mes) {
        service.generateCurso(anho, mes);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/ajuste/preview")
    @RequierePermiso(value = "contratados.ajuste.ejecutar", permitirServicio = true)
    public ResponseEntity<ContratoAjusteResponse> previewAjuste(@RequestBody ContratoAjusteRequest request) {
        validarAjuste(request);
        return ResponseEntity.ok(ContratoAjusteResponse.of(
                service.previewAjuste(request.referencia(), request.porcentaje())));
    }

    @PostMapping("/ajuste")
    @RequierePermiso(value = "contratados.ajuste.ejecutar", permitirServicio = true)
    public ResponseEntity<ContratoAjusteResponse> aplicarAjuste(@RequestBody ContratoAjusteRequest request) {
        validarAjuste(request);
        return ResponseEntity.ok(ContratoAjusteResponse.of(
                service.aplicarAjuste(request.referencia(), request.porcentaje())));
    }

    @GetMapping("/rio/{referencia}")
    @RequierePermiso(value = "contratados.ajuste.exportar", permitirServicio = true)
    public ResponseEntity<Resource> generarRio(
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime referencia) {
        byte[] contenido = rioService.generar(referencia);
        return archivo(contenido, "beneficiarios-rio-" + referencia.toLocalDate() + ".xlsx");
    }

    @GetMapping("/acreditacion/preview/{fecha}/{envio}/{anho}/{mes}")
    @RequierePermiso(value = "contratados.santander.generar", permitirServicio = true)
    public ResponseEntity<ContratoAcreditacionResponse> previewAcreditacion(
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime fecha,
            @PathVariable Integer envio, @PathVariable Integer anho, @PathVariable Integer mes) {
        return ResponseEntity.ok(ContratoAcreditacionResponse.of(
                acreditacionService.previsualizar(fecha, envio, anho, mes)));
    }

    @PostMapping("/acreditacion/generar/{fecha}/{envio}/{anho}/{mes}")
    @RequierePermiso(value = "contratados.santander.generar", permitirServicio = true)
    public ResponseEntity<Resource> generarAcreditacion(
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime fecha,
            @PathVariable Integer envio, @PathVariable Integer anho, @PathVariable Integer mes) {
        ContratoAcreditacion acreditacion = acreditacionService.generar(fecha, envio, anho, mes);
        String nombre = "santander-contratados-" + fecha.toLocalDate() + "-" + envio + ".txt";
        return archivo(acreditacion.contenido(), nombre);
    }

    @DeleteMapping("/acreditacion/{fecha}/{envio}")
    @RequierePermiso(value = "contratados.santander.anular", permitirServicio = true)
    public ResponseEntity<Boolean> anularAcreditacion(
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime fecha,
            @PathVariable Integer envio) {
        return ResponseEntity.ok(acreditacionService.anular(fecha, envio));
    }

    private static void validarAjuste(ContratoAjusteRequest request) {
        if (request == null || request.referencia() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta la fecha de referencia");
        }
        if (request.porcentaje() == null || request.porcentaje().compareTo(BigDecimal.ZERO) == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El porcentaje de ajuste debe ser distinto de 0");
        }
    }

    private static ResponseEntity<Resource> archivo(byte[] contenido, String nombre) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(contenido.length)
                .body(new ByteArrayResource(contenido));
    }
}
