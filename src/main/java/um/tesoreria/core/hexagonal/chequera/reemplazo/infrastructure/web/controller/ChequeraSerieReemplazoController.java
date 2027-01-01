package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.service.ChequeraSerieReemplazoService;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;

@RestController
@RequestMapping("/api/tesoreria/core/chequeraSerieReemplazo")
@RequiredArgsConstructor
public class ChequeraSerieReemplazoController {

    private final ChequeraSerieReemplazoService service;

    @GetMapping("/unique/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    public ResponseEntity<ChequeraSerieReemplazo> findByUnique(@PathVariable Integer facultadId,
                                                               @PathVariable Integer tipoChequeraId,
                                                               @PathVariable Long chequeraSerieId) {
        return ResponseEntity.ok(service.findByUnique(facultadId, tipoChequeraId, chequeraSerieId));
    }
}
