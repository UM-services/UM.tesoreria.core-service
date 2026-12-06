package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.service.GeneracionArchivoService;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.InconsistenciaGeneracion;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.in.ConsultarInconsistenciasGeneracionUseCase;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ConsultarInconsistenciasGeneracionUseCaseImpl implements ConsultarInconsistenciasGeneracionUseCase {

    private final GeneracionArchivoService service;

    @Override
    public List<InconsistenciaGeneracion> inconsistencias(OffsetDateTime desde, OffsetDateTime hasta) {
        return service.inconsistenciasPeriodo(desde, hasta);
    }

}
