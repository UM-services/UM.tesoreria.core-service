package um.tesoreria.core.hexagonal.contable.bancaria.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.model.Bancaria;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.CreateBancariaUseCase;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.DeleteBancariaUseCase;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.FindAllBancariasUseCase;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.GetBancariaByIdUseCase;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.GetBancariaUsoUseCase;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.UpdateBancariaUseCase;
import um.tesoreria.core.hexagonal.contable.bancaria.infrastructure.web.dto.BancariaRequest;
import um.tesoreria.core.hexagonal.contable.bancaria.infrastructure.web.dto.BancariaResponse;
import um.tesoreria.core.hexagonal.contable.bancaria.infrastructure.web.dto.BancariaUsoResponse;
import um.tesoreria.core.hexagonal.contable.bancaria.infrastructure.web.mapper.BancariaDtoMapper;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/bancaria", "/api/tesoreria/core/bancaria"})
@RequiredArgsConstructor
public class BancariaController {

    private final FindAllBancariasUseCase findAllUseCase;
    private final GetBancariaByIdUseCase getUseCase;
    private final GetBancariaUsoUseCase usoUseCase;
    private final CreateBancariaUseCase createUseCase;
    private final UpdateBancariaUseCase updateUseCase;
    private final DeleteBancariaUseCase deleteUseCase;
    private final BancariaDtoMapper dtoMapper;
    private final GetCuentaByNumeroCuentaUseCase getCuentaUseCase;

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        return ResponseEntity.ok(findAllUseCase.findAll().stream().map(this::legacyListado).toList());
    }

    /** Listado legacy: conserva las claves históricas, incluida la cuenta contable anidada y sin uuid. */
    private Map<String, Object> legacyListado(Bancaria bancaria) {
        Map<String, Object> fila = new LinkedHashMap<>();
        fila.put("bancariaId", bancaria.getBancariaId());
        fila.put("banco", bancaria.getBanco());
        fila.put("numero", bancaria.getNumero());
        fila.put("cbu", bancaria.getCbu());
        fila.put("titular", bancaria.getTitular());
        fila.put("cuit", bancaria.getCuit());
        fila.put("numeroCuenta", bancaria.getNumeroCuenta());
        fila.put("proveedorId", bancaria.getProveedorId());
        fila.put("cuenta", bancaria.getNumeroCuenta() == null ? null
                : legacyCuenta(bancaria.getNumeroCuenta()));
        fila.put("created", bancaria.getCreated());
        fila.put("updated", bancaria.getUpdated());
        return fila;
    }

    private Map<String, Object> legacyCuenta(java.math.BigDecimal numeroCuenta) {
        return getCuentaUseCase.getCuentaByNumeroCuenta(numeroCuenta).map(cuenta -> {
            Map<String, Object> json = new LinkedHashMap<>();
            json.put("numeroCuenta", cuenta.getNumeroCuenta());
            json.put("nombre", cuenta.getNombre());
            json.put("integradora", cuenta.getIntegradora());
            json.put("grado", cuenta.getGrado());
            json.put("grado1", cuenta.getGrado1());
            json.put("grado2", cuenta.getGrado2());
            json.put("grado3", cuenta.getGrado3());
            json.put("grado4", cuenta.getGrado4());
            json.put("geograficaId", cuenta.getGeograficaId());
            json.put("fechaBloqueo", cuenta.getFechaBloqueo());
            json.put("visible", cuenta.getVisible());
            json.put("cuentaContableId", cuenta.getCuentaContableId());
            json.put("geografica", null);
            json.put("created", cuenta.getCreated());
            json.put("updated", cuenta.getUpdated());
            return json;
        }).orElse(null);
    }

    // Lecturas y escrituras nuevas: fachada del slice contable/bancaria; sus errores los responde BancariaExceptionAdvice.
    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/{bancariaId}")
    public ResponseEntity<BancariaResponse> findByBancariaId(@PathVariable Long bancariaId) {
        return ResponseEntity.ok(dtoMapper.toResponse(getUseCase.getBancariaById(bancariaId)));
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/{bancariaId}/uso")
    public ResponseEntity<BancariaUsoResponse> uso(@PathVariable Long bancariaId) {
        return ResponseEntity.ok(dtoMapper.toResponse(usoUseCase.getBancariaUso(bancariaId)));
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<BancariaResponse> add(@RequestBody BancariaRequest request) {
        return ResponseEntity.ok(dtoMapper.toResponse(createUseCase.createBancaria(dtoMapper.toDomain(request))));
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @PutMapping("/{bancariaId}")
    public ResponseEntity<BancariaResponse> update(@RequestBody BancariaRequest request, @PathVariable Long bancariaId) {
        return ResponseEntity.ok(dtoMapper.toResponse(
                updateUseCase.updateBancaria(bancariaId, dtoMapper.toDomain(request))));
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @DeleteMapping("/{bancariaId}")
    public ResponseEntity<Void> delete(@PathVariable Long bancariaId) {
        deleteUseCase.deleteBancaria(bancariaId);
        return ResponseEntity.noContent().build();
    }

}
