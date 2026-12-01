package um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosResultado;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.dto.AsientoSueldosLineaRequest;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.dto.AsientoSueldosLineaResponse;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.dto.AsientoSueldosResponse;

@Component
public class AsientoSueldosDtoMapper {

    public AsientoSueldosLinea toLinea(AsientoSueldosLineaRequest request) {
        return new AsientoSueldosLinea(request.numeroCuenta(), null, request.debita(), request.importe(),
                request.concepto());
    }

    public List<AsientoSueldosLinea> toLineas(List<AsientoSueldosLineaRequest> requests) {
        return requests == null ? List.of() : requests.stream().map(this::toLinea).toList();
    }

    public AsientoSueldosLineaResponse toLineaResponse(AsientoSueldosLinea linea) {
        return new AsientoSueldosLineaResponse(linea.numeroCuenta(), linea.nombreCuenta(), linea.debita(),
                linea.importe(), linea.concepto());
    }

    public AsientoSueldosResponse toResponse(AsientoSueldosResultado resultado) {
        return new AsientoSueldosResponse(resultado.fecha(), resultado.orden(), resultado.vinculo(),
                resultado.totalDebe(), resultado.totalHaber(), resultado.cuadra(),
                resultado.lineas().stream().map(this::toLineaResponse).toList());
    }
}
