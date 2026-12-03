package um.tesoreria.core.client.haberes.core;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoHaberes;

@FeignClient(name = "haberes-core-service", contextId = "cursoClient", path = "/api/haberes/core/curso", configuration = HaberesServiceTokenFeignConfig.class)
public interface CursoClient {

    @GetMapping("/{cursoId}")
    CursoHaberes findByCursoId(@PathVariable Long cursoId);

    @GetMapping("/geograficasinfiltro/{facultadId}/{geograficaId}")
    List<CursoHaberes> findAllByFacultadIdAndGeograficaId(@PathVariable Integer facultadId,
            @PathVariable Integer geograficaId);

    @PostMapping("/geografica/{facultadId}/{geograficaId}")
    List<CursoHaberes> findAllByGeograficaAndConditions(@RequestBody List<String> conditions,
            @PathVariable Integer facultadId, @PathVariable Integer geograficaId);

}
