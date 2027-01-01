package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.extern;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.SyncLocalidadUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.SyncProvinciaUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.UbicacionDomicilioPort;

@Component
@Slf4j
@RequiredArgsConstructor
public class UbicacionDomicilioAdapter implements UbicacionDomicilioPort {

    private final SyncProvinciaUseCase syncProvinciaUseCase;
    private final SyncLocalidadUseCase syncLocalidadUseCase;

    @Override
    public void sincronizarProvinciaYLocalidad(Integer facultadId, Integer provinciaId, Integer localidadId) {
        log.info("CAPTURE[usecase] -> sincronizando provincia facultadId={}, provinciaId={}", facultadId, provinciaId);
        syncProvinciaUseCase.sync(facultadId, provinciaId);
        log.info("CAPTURE[usecase] -> sincronizando localidad facultadId={}, provinciaId={}, localidadId={}",
                facultadId, provinciaId, localidadId);
        syncLocalidadUseCase.sync(facultadId, provinciaId, localidadId);
    }
}
