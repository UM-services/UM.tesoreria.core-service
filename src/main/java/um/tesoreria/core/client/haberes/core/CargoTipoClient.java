package um.tesoreria.core.client.haberes.core;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CargoTipo;

@FeignClient(name = "haberes-core-service", contextId = "cargoTipoClient", path = "/api/haberes/core/cargotipo", configuration = HaberesServiceTokenFeignConfig.class)
public interface CargoTipoClient {

    @GetMapping("/{cargoTipoId}")
    CargoTipo findByCargoTipoId(@PathVariable Integer cargoTipoId);

    @GetMapping("/")
    List<CargoTipo> findAll();

}
