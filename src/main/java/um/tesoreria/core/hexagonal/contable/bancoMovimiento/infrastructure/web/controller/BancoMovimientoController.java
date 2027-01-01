package um.tesoreria.core.hexagonal.contable.bancoMovimiento.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.application.service.BancoMovimientoService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/bancoMovimiento", "/api/tesoreria/core/bancoMovimiento"})
@RequiredArgsConstructor
public class BancoMovimientoController {

    private final BancoMovimientoService service;

}
