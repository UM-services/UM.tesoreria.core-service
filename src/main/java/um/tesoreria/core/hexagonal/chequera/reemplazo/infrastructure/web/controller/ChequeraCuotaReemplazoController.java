package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.service.ChequeraCuotaReemplazoService;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraCuotaReemplazo;

import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/core/chequeraCuotaReemplazo")
@RequiredArgsConstructor
public class ChequeraCuotaReemplazoController {

    private final ChequeraCuotaReemplazoService service;

    @GetMapping("/chequera/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}")
    public ResponseEntity<List<ChequeraCuotaReemplazo>> findAllByChequera(@PathVariable Integer facultadId,
                                                                          @PathVariable Integer tipoChequeraId,
                                                                          @PathVariable Long chequeraSerieId,
                                                                          @PathVariable Integer alternativaId) {
        return ResponseEntity.ok(service.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
                facultadId, tipoChequeraId, chequeraSerieId, alternativaId));
    }
}
