/**
 * 
 */
package um.tesoreria.core.controller.facade;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoAjusteRequest;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoAjusteResponse;
import um.tesoreria.core.model.ContratoFactura;
import um.tesoreria.core.service.facade.ContratoAcreditacion;
import um.tesoreria.core.service.facade.ContratoAcreditacionService;
import um.tesoreria.core.service.facade.ContratoRioService;
import um.tesoreria.core.service.facade.ContratoToolService;

/**
 * @author daniel
 *
 */
@RestController
@RequestMapping({"/contratotool", "/api/core/contratotool", "/api/tesoreria/core/contratotool"})
@RequiredArgsConstructor
public class ContratoToolController {

	private final ContratoToolService service;
	private final ContratoRioService rioService;
	private final ContratoAcreditacionService acreditacionService;

	@PostMapping("/addfactura")
	public ResponseEntity<Boolean> addFactura(@RequestBody ContratoFactura contratofactura) {
        return ResponseEntity.ok(service.addFactura(contratofactura));
	}

	@DeleteMapping("/deletefactura/{contratofacturaId}")
	public ResponseEntity<Boolean> deleteFactura(@PathVariable Long contratofacturaId) {
        return ResponseEntity.ok(service.deleteFactura(contratofacturaId));
	}

	@DeleteMapping("/deletecontrato/{contratoId}")
	public ResponseEntity<Boolean> deleteContrato(@PathVariable Long contratoId) {
        return ResponseEntity.ok(service.deleteContrato(contratoId));
	}

	@GetMapping("/depuracontrato/{contratoId}")
	public ResponseEntity<Boolean> depuraContrato(@PathVariable Long contratoId) {
        return ResponseEntity.ok(service.depuraContrato(contratoId));
	}

	@PostMapping("/savecontrato")
	public ResponseEntity<Boolean> saveContrato(@RequestBody Contrato contrato) {
        return ResponseEntity.ok(service.saveContrato(contrato));
	}

	@GetMapping("/anulaenvio/{fecha}/{envio}")
	public ResponseEntity<Boolean> anulaEnvio(@PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime fecha,
			@PathVariable Integer envio) {
        return ResponseEntity.ok(service.anulaEnvio(fecha, envio));
	}

	@GetMapping("/reset/marca/temporal/{contratoId}")
	public ResponseEntity<Boolean> resetMarcaTemporal(@PathVariable Long contratoId) {
		return ResponseEntity.ok(service.resetMarcaTemporal(contratoId));
	}

	@GetMapping("/savecurso/{cursoId}/{contratoId}/{cargotipoId}/{horasSemanales}")
	public ResponseEntity<Boolean> saveCurso(@PathVariable Long cursoId,
                                             @PathVariable Long contratoId,
                                             @PathVariable Integer cargotipoId,
                                             @PathVariable BigDecimal horasSemanales) {
        return ResponseEntity.ok(service.saveCurso(cursoId, contratoId, cargotipoId, horasSemanales));
	}

	@DeleteMapping("deleteCurso/{cursoCargoContratadoId}")
	public ResponseEntity<Void> deleteCurso(@PathVariable Long cursoCargoContratadoId) {
		service.deleteCurso(cursoCargoContratadoId);
        return ResponseEntity.noContent().build();
	}

	// Se agrega sólo para arreglar la consistencia de las asignaciones
	@GetMapping("/generatecurso/{anho}/{mes}")
	public ResponseEntity<Void> generateCurso(@PathVariable Integer anho, @PathVariable Integer mes) {
		service.generateCurso(anho, mes);
        return ResponseEntity.noContent().build();
	}

	// ------------------------------------------------------------------
	// Ajuste masivo de cánones (legacy frmContratoAjustar)
	// ------------------------------------------------------------------

	/** Vista previa del ajuste: no persiste nada. */
	@PostMapping("/ajuste/preview")
	@RequierePermiso("contratados.ajuste.ejecutar")
	public ResponseEntity<ContratoAjusteResponse> previewAjuste(@RequestBody ContratoAjusteRequest request) {
		validarAjuste(request);
		return ResponseEntity.ok(ContratoAjusteResponse.of(
				service.previewAjuste(request.referencia(), request.porcentaje())));
	}

	/** Aplica el ajuste: cambia el canon del contrato, sin tocar los períodos ya generados. */
	@PostMapping("/ajuste")
	@RequierePermiso("contratados.ajuste.ejecutar")
	public ResponseEntity<ContratoAjusteResponse> aplicarAjuste(@RequestBody ContratoAjusteRequest request) {
		validarAjuste(request);
		return ResponseEntity.ok(ContratoAjusteResponse.of(
				service.aplicarAjuste(request.referencia(), request.porcentaje())));
	}

	/**
	 * «Generar Río»: planilla de alta de beneficiarios para el banco con los contratos
	 * vigentes a la fecha de referencia.
	 */
	@GetMapping("/rio/{referencia}")
	@RequierePermiso("contratados.ajuste.exportar")
	public ResponseEntity<Resource> generarRio(
			@PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime referencia) {
		byte[] contenido = rioService.generar(referencia);
		return archivo(contenido, "beneficiarios-rio-" + referencia.toLocalDate() + ".xlsx");
	}

	// ------------------------------------------------------------------
	// Archivo Santander de contratados (legacy frmGenSantander)
	// ------------------------------------------------------------------

	/** Vista previa: aceptados/rechazos del envío sin modificar datos. */
	@GetMapping("/acreditacion/preview/{fecha}/{envio}/{anho}/{mes}")
	@RequierePermiso("contratados.santander.generar")
	public ResponseEntity<ContratoAcreditacion> previewAcreditacion(
			@PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime fecha,
			@PathVariable Integer envio, @PathVariable Integer anho, @PathVariable Integer mes) {
		return ResponseEntity.ok(acreditacionService.previsualizar(fecha, envio, anho, mes));
	}

	/** Genera el archivo y marca las facturas (pendiente = 0, acreditación, envío). */
	@PostMapping("/acreditacion/generar/{fecha}/{envio}/{anho}/{mes}")
	@RequierePermiso("contratados.santander.generar")
	public ResponseEntity<Resource> generarAcreditacion(
			@PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime fecha,
			@PathVariable Integer envio, @PathVariable Integer anho, @PathVariable Integer mes) {
		ContratoAcreditacion acreditacion = acreditacionService.generar(fecha, envio, anho, mes);
		String nombre = "santander-contratados-" + fecha.toLocalDate() + "-" + envio + ".txt";
		return archivo(acreditacion.contenido(), nombre);
	}

	/** Anula un envío: restituye pendiente, limpia acreditación y envío. */
	@DeleteMapping("/acreditacion/{fecha}/{envio}")
	@RequierePermiso("contratados.santander.anular")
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
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El porcentaje de ajuste debe ser distinto de 0");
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
