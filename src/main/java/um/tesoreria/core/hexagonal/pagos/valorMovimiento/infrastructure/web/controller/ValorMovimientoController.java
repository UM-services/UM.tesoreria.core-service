package um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.exception.ValorMovimientoException;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.service.ValorMovimientoService;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.web.mapper.ValorMovimientoLegacyJsonMapper;

import java.util.Map;

@RestController
@RequestMapping({"/valorMovimiento", "/api/tesoreria/core/valorMovimiento"})
@RequiredArgsConstructor
public class ValorMovimientoController {

    private final ValorMovimientoService service;
    private final GetValorByIdUseCase getValorByIdUseCase;
    private final ValorMovimientoLegacyJsonMapper mapper;

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/{valorMovimientoId}")
    public ResponseEntity<Map<String, Object>> findByValorMovimientoId(@PathVariable Long valorMovimientoId) {
        try {
            return ResponseEntity.ok(legacy(service.findByValorMovimientoId(valorMovimientoId)));
        } catch (ValorMovimientoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/numero/{valorId}/{numero}")
    public ResponseEntity<Map<String, Object>> findByNumero(@PathVariable Integer valorId, @PathVariable Long numero) {
        try {
            return ResponseEntity.ok(legacy(service.findByNumero(valorId, numero)));
        } catch (ValorMovimientoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/banco/{valorId}/{numero}/{bancariaId}")
    public ResponseEntity<Map<String, Object>> findByBanco(@PathVariable Integer valorId, @PathVariable Long numero,
                                                           @PathVariable Long bancariaId) {
        try {
            return ResponseEntity.ok(legacy(service.findByBanco(valorId, numero, bancariaId)));
        } catch (ValorMovimientoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    private Map<String, Object> legacy(ValorMovimiento valorMovimiento) {
        Map<String, Object> valor = valorMovimiento.valorId() == null ? null
                : getValorByIdUseCase.getValorById(valorMovimiento.valorId())
                .map(mapper::valor).orElse(null);
        Map<String, Object> bancaria = valorMovimiento.bancariaIdOrigen() == null ? null
                : mapper.bancaria(valorMovimiento.bancariaIdOrigen());
        return mapper.valorMovimiento(valorMovimiento, valor, bancaria);
    }
}
