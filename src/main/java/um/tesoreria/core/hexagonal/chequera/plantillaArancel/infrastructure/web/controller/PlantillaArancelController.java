package um.tesoreria.core.hexagonal.chequera.plantillaArancel.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.ports.in.PlantillaArancelUseCase;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.infrastructure.web.dto.PlantillaArancelResponse;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.infrastructure.web.mapper.PlantillaArancelDtoMapper;

import java.util.List;

@RestController
@RequestMapping({"/plantillaarancel", "/api/tesoreria/core/plantillaarancel"})
@RequiredArgsConstructor
public class PlantillaArancelController {

    private final PlantillaArancelUseCase service;
    private final PlantillaArancelDtoMapper mapper;

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/plantilla/{facultadId}/{lectivoId}/{tipochequeraId}/{aranceltipoId}")
    public ResponseEntity<List<PlantillaArancelResponse>> findAllByPlantilla(@PathVariable Integer facultadId,
                                                                     @PathVariable Integer lectivoId,
                                                                     @PathVariable Integer tipochequeraId,
                                                                     @PathVariable Integer aranceltipoId) {
        return ResponseEntity.ok(service.findAllByPlantilla(facultadId, lectivoId, tipochequeraId, aranceltipoId)
                .stream().map(mapper::toResponse).toList());
    }
}
