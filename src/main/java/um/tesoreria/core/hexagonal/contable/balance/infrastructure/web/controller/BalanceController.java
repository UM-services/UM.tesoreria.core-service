/**
 *
 */
package um.tesoreria.core.hexagonal.contable.balance.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import um.tesoreria.core.hexagonal.contable.balance.application.service.BalanceService;
import um.tesoreria.core.hexagonal.contable.balance.application.service.MayorConsultaService;
import um.tesoreria.core.hexagonal.contable.balance.application.service.SumasSaldosService;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorConsultaRequest;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorConsultaResponse;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SumasSaldosRequest;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SumasSaldosResponse;

/**
 * @author daniel
 *
 */
@RestController
@RequestMapping({"/balance", "/api/tesoreria/core/balance"})
@RequiredArgsConstructor
public class BalanceController {

    private final BalanceService service;
    private final MayorConsultaService mayorConsultaService;
    private final SumasSaldosService sumasSaldosService;

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/sumasysaldos/{desde}/{hasta}")
    public ResponseEntity<Resource> makeSumasSaldos2(
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime desde,
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime hasta) {
        return excel(service.makeSumasSaldos(desde, hasta), "sumas_y_saldos.xlsx");
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @PostMapping("/sumasysaldos/consulta")
    public ResponseEntity<SumasSaldosResponse> consultarSumasSaldos(@RequestBody SumasSaldosRequest request) {
        return ResponseEntity.ok(sumasSaldosService.consultar(request));
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @PostMapping("/mayor/consulta")
    public ResponseEntity<MayorConsultaResponse> consultarMayor(@RequestBody MayorConsultaRequest request) {
        return ResponseEntity.ok(mayorConsultaService.consultar(request));
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/mayor/{numeroCuenta}/{desde}/{hasta}")
    public ResponseEntity<Resource> makeMayor(@PathVariable BigDecimal numeroCuenta,
                                              @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime desde,
                                              @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime hasta) {
        return excel(service.makeMayor(numeroCuenta, desde, hasta), "mayor.xlsx");
    }

    private ResponseEntity<Resource> excel(byte[] contenido, String nombre) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nombre);
        headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
        headers.add("Pragma", "no-cache");
        headers.add("Expires", "0");
        return ResponseEntity.ok().headers(headers).contentLength(contenido.length)
                .contentType(MediaType.APPLICATION_OCTET_STREAM).body(new ByteArrayResource(contenido));
    }
}
