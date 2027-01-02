package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception.ChequeraCuotaException;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaDeudaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.dto.ChequeraCuotaRequest;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.dto.ChequeraCuotaResponse;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.dto.CuotaPeriodoResponse;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.dto.DeudaChequeraResponse;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.dto.RecalcularBarrasLoteRequest;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.dto.RecalcularBarrasLoteResponse;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.web.mapper.ChequeraCuotaDtoMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;

@RestController
@RequestMapping({"/chequeraCuota", "/api/tesoreria/core/chequeraCuota"})
@RequiredArgsConstructor
public class ChequeraCuotaController {

    private final ChequeraCuotaService service;
    private final ChequeraCuotaDeudaService chequeraCuotaDeudaService;
    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final CalculateDeudaUseCase calculateDeudaUseCase;
    private final ChequeraCuotaDtoMapper chequeraCuotaDtoMapper;

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/chequera/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}")
    public ResponseEntity<List<ChequeraCuotaResponse>> findAllByChequera(@PathVariable Integer facultadId,
                                                                       @PathVariable Integer tipoChequeraId, @PathVariable Long chequeraSerieId,
                                                                       @PathVariable Integer alternativaId) {
        List<ChequeraCuotaResponse> responses = service.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(facultadId,
                tipoChequeraId, chequeraSerieId, alternativaId).stream()
                .map(chequeraCuotaDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/chequera/pendientes/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}")
    public ResponseEntity<List<ChequeraCuotaResponse>> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdPendientes(@PathVariable Integer facultadId,
                                                                                                                                       @PathVariable Integer tipoChequeraId, @PathVariable Long chequeraSerieId,
                                                                                                                                       @PathVariable Integer alternativaId) {
        List<ChequeraCuotaResponse> responses = service.findAllPendientes(facultadId, tipoChequeraId, chequeraSerieId, alternativaId).stream()
                .map(chequeraCuotaDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Reglas legacy de importes y vencimientos. El modelo unificado (código de barras, importes y
     * vencimientos, con los datos del dueño de la chequera) se expone en
     * {@code GET /api/tesoreria/core/cobranza/generacion/inconsistencias/{desde}/{hasta}}.
     */
    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/inconsistencias/{desde}/{hasta}")
    public ResponseEntity<List<ChequeraCuotaResponse>> findAllInconsistencias(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde, @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta) {
        List<ChequeraCuotaResponse> responses = service.findAllInconsistencias(desde, hasta, false).stream()
                .map(chequeraCuotaDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/deudaRango/{desde}/{hasta}/{reduced}")
    public ResponseEntity<List<ChequeraCuotaDeuda>> findAllDeudaRango(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde, @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta, @PathVariable Boolean reduced) {
        return ResponseEntity.ok(chequeraCuotaDeudaService.findAllByRango(desde, hasta, reduced, null, service));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/deudaRango/grupo/{grupo}/{desde}/{hasta}/{reduced}")
    public ResponseEntity<List<ChequeraCuotaDeuda>> findAllGrupoDeudaRango(@PathVariable Integer grupo, @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde, @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta, @PathVariable Boolean reduced) {
        return ResponseEntity.ok(chequeraCuotaDeudaService.findAllByGrupoRango(grupo, desde, hasta, reduced, null, service));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/deudaPosgradoRango/{desde}/{hasta}")
    public ResponseEntity<List<ChequeraCuotaDeuda>> findAllDeudaPosgradoRango(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde, @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta) {
        return ResponseEntity.ok(chequeraCuotaDeudaService.findAllPosgradoByRango(desde, hasta, service));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/deudaMacroRango/{desde}/{hasta}")
    public ResponseEntity<List<ChequeraCuotaDeuda>> findAllDeudaMacroRango(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde, @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta) {
        return ResponseEntity.ok(chequeraCuotaDeudaService.findAllMacroByRango(desde, hasta, service));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/{chequeraCuotaId}")
    public ResponseEntity<ChequeraCuotaResponse> findByChequeraCuotaId(@PathVariable Long chequeraCuotaId) {
        try {
            var domain = service.findByChequeraCuotaId(chequeraCuotaId);
            return ResponseEntity.ok(chequeraCuotaDtoMapper.toResponse(domain));
        } catch (ChequeraCuotaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/unique/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{productoId}/{alternativaId}/{cuotaId}")
    public ResponseEntity<ChequeraCuotaResponse> findByUnique(@PathVariable Integer facultadId,
                                                            @PathVariable Integer tipoChequeraId, @PathVariable Long chequeraSerieId, @PathVariable Integer productoId,
                                                            @PathVariable Integer alternativaId, @PathVariable Integer cuotaId) {
        try {
            var domain = service.findByUnique(facultadId, tipoChequeraId, chequeraSerieId,
                    productoId, alternativaId, cuotaId);
            return ResponseEntity.ok(chequeraCuotaDtoMapper.toResponse(domain));
        } catch (ChequeraCuotaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/deuda/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    public ResponseEntity<DeudaChequeraResponse> calculateDeuda(@PathVariable Integer facultadId,
                                                                @PathVariable Integer tipoChequeraId,
                                                                @PathVariable Long chequeraSerieId) {
        var serie = getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(s -> new CalculateDeudaUseCase.SerieDeuda(
                        s.getPersonaId(), s.getDocumentoId(), s.getFacultadId(), s.getTipoChequeraId(),
                        s.getChequeraSerieId(), s.getLectivoId(), s.getAlternativaId(), s.getChequeraId()))
                .orElse(null);
        return ResponseEntity.ok(chequeraCuotaDtoMapper.toResponse(
                calculateDeudaUseCase.calculateDeudaExtended(serie)));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/updateBarras/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    public ResponseEntity<List<ChequeraCuotaResponse>> updateBarras(@PathVariable Integer facultadId, @PathVariable Integer tipoChequeraId,
                                                                   @PathVariable Long chequeraSerieId) {
        List<ChequeraCuotaResponse> responses = service.updateBarras(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(chequeraCuotaDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    /**
     * Recalcula el código de barras de una cuota desde sus importes/vencimientos actuales.
     * Rechaza la operación si los datos son incoherentes, para no mover fechas en silencio.
     */
    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PostMapping("/{chequeraCuotaId}/recalcular-barras")
    public ResponseEntity<ChequeraCuotaResponse> recalcularBarras(@PathVariable Long chequeraCuotaId) {
        try {
            return ResponseEntity.ok(chequeraCuotaDtoMapper.toResponse(service.recalcularBarras(chequeraCuotaId)));
        } catch (ChequeraCuotaException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la cuota " + chequeraCuotaId);
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        }
    }

    /**
     * Recalcula en lote sólo las cuotas indicadas (las inconsistentes de un período). Las cuotas
     * con datos incoherentes se omiten y se informan en {@code omitidas}.
     */
    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PostMapping("/recalcular-barras/lote")
    public ResponseEntity<RecalcularBarrasLoteResponse> recalcularBarrasLote(
            @RequestBody RecalcularBarrasLoteRequest request) {
        try {
            var resultado = service.recalcularBarrasLote(request.chequeraCuotaIds());
            var response = new RecalcularBarrasLoteResponse(resultado.procesadas(), resultado.recalculadas(),
                    resultado.omitidas().stream()
                            .map(omitida -> new RecalcularBarrasLoteResponse.OmitidaResponse(
                                    omitida.chequeraCuotaId(), omitida.motivo()))
                            .toList());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * Actualiza los importes/vencimientos de una cuota y recalcula el código de barras.
     * El request debe traer la cuota completa (la pantalla la obtiene antes de editar).
     */
    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PutMapping("/{chequeraCuotaId}")
    public ResponseEntity<ChequeraCuotaResponse> update(@PathVariable Long chequeraCuotaId,
                                                        @RequestBody ChequeraCuotaRequest request) {
        try {
            ChequeraCuota cuota = chequeraCuotaDtoMapper.toDomain(request);
            validarDatosCuota(cuota);
            return ResponseEntity.ok(chequeraCuotaDtoMapper.toResponse(service.update(cuota, chequeraCuotaId)));
        } catch (ChequeraCuotaException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la cuota " + chequeraCuotaId);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    private void validarDatosCuota(ChequeraCuota cuota) {
        if (cuota.getVencimiento1() == null || cuota.getVencimiento2() == null
                || cuota.getVencimiento3() == null) {
            throw new IllegalArgumentException("Faltan vencimientos: se requieren los tres");
        }
        if (cuota.getImporte1() == null || cuota.getImporte2() == null || cuota.getImporte3() == null) {
            throw new IllegalArgumentException("Faltan importes: se requieren los tres");
        }
        if (cuota.getVencimiento1() != null && cuota.getVencimiento2() != null
                && cuota.getVencimiento2().isBefore(cuota.getVencimiento1())) {
            throw new IllegalArgumentException("El 2do vencimiento no puede ser anterior al 1ro");
        }
        if (cuota.getVencimiento2() != null && cuota.getVencimiento3() != null
                && cuota.getVencimiento3().isBefore(cuota.getVencimiento2())) {
            throw new IllegalArgumentException("El 3er vencimiento no puede ser anterior al 2do");
        }
        if (cuota.getImporte1() != null && cuota.getImporte2() != null
                && cuota.getImporte2().compareTo(cuota.getImporte1()) < 0) {
            throw new IllegalArgumentException("El 2do importe no puede ser menor que el 1ro");
        }
        if (cuota.getImporte2() != null && cuota.getImporte3() != null
                && cuota.getImporte3().compareTo(cuota.getImporte2()) < 0) {
            throw new IllegalArgumentException("El 3er importe no puede ser menor que el 2do");
        }
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/periodos/lectivo/{lectivoId}")
    public ResponseEntity<List<CuotaPeriodoResponse>> findAllPeriodosLectivo(@PathVariable Integer lectivoId) {
        return ResponseEntity.ok(service.findAllPeriodosLectivo(lectivoId).stream()
                .map(chequeraCuotaDtoMapper::toPeriodoResponse)
                .toList());
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/cuotaActual/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{productoId}/{alternativaId}")
    public ResponseEntity<ChequeraCuotaResponse> getCuotaActual(@PathVariable Integer facultadId,
                                                                 @PathVariable Integer tipoChequeraId,
                                                                 @PathVariable Long chequeraSerieId,
                                                                 @PathVariable Integer productoId,
                                                                 @PathVariable Integer alternativaId) {
        try {
            var domain = service.getCuotaActual(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, OffsetDateTime.now());
            return ResponseEntity.ok(chequeraCuotaDtoMapper.toResponse(domain));
        } catch (ChequeraCuotaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

}
