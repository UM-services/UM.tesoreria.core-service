package um.tesoreria.core.hexagonal.contable.asientoManual.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.AsientoManualLinea;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.AsientoManualResultado;
import um.tesoreria.core.hexagonal.contable.asientoManual.infrastructure.web.dto.AsientoManualLineaRequest;
import um.tesoreria.core.hexagonal.contable.asientoManual.infrastructure.web.dto.AsientoManualLineaResponse;
import um.tesoreria.core.hexagonal.contable.asientoManual.infrastructure.web.dto.AsientoManualResponse;

import java.util.List;

@Component
public class AsientoManualDtoMapper {

    public AsientoManualLinea toLinea(AsientoManualLineaRequest request) {
        return new AsientoManualLinea(request.numeroCuenta(), null, request.debita(), request.importe());
    }

    public List<AsientoManualLinea> toLineas(List<AsientoManualLineaRequest> requests) {
        return requests == null ? List.of() : requests.stream().map(this::toLinea).toList();
    }

    public AsientoManualLineaResponse toLineaResponse(AsientoManualLinea linea) {
        return new AsientoManualLineaResponse(linea.numeroCuenta(), linea.nombreCuenta(),
                linea.debita(), linea.importe());
    }

    public AsientoManualResponse toResponse(AsientoManualResultado resultado) {
        return new AsientoManualResponse(resultado.fecha(), resultado.orden(), resultado.vinculo(),
                resultado.totalDebe(), resultado.totalHaber(), resultado.cuadra(),
                resultado.lineas().stream().map(this::toLineaResponse).toList());
    }
}
