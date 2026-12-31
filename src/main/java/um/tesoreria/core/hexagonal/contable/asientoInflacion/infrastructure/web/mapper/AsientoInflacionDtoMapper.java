package um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.AsientoInflacionLinea;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.AsientoInflacionResultado;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.dto.AsientoInflacionLineaResponse;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.dto.AsientoInflacionResponse;

@Component
public class AsientoInflacionDtoMapper {

    public AsientoInflacionLineaResponse toLineaResponse(AsientoInflacionLinea linea) {
        return new AsientoInflacionLineaResponse(
                linea.numeroCuenta(),
                linea.nombreCuenta(),
                linea.debita(),
                linea.importe());
    }

    public AsientoInflacionResponse toResponse(AsientoInflacionResultado resultado) {
        return new AsientoInflacionResponse(
                resultado.fecha(),
                resultado.orden(),
                resultado.vinculo(),
                resultado.totalDebe(),
                resultado.totalHaber(),
                resultado.cuadra(),
                resultado.lineas().stream().map(this::toLineaResponse).toList());
    }
}
