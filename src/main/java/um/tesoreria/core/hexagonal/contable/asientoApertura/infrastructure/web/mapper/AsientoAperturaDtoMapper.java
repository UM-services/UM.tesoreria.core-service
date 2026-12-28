package um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.AsientoAperturaLinea;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.AsientoAperturaResultado;
import um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.web.dto.AperturaLineaRequest;
import um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.web.dto.AperturaLineaResponse;
import um.tesoreria.core.hexagonal.contable.asientoApertura.infrastructure.web.dto.AperturaResponse;

import java.util.List;

@Component
public class AsientoAperturaDtoMapper {

    public AsientoAperturaLinea toLinea(AperturaLineaRequest request) {
        return new AsientoAperturaLinea(request.numeroCuenta(), null, request.debita(), request.importe());
    }

    public List<AsientoAperturaLinea> toLineas(List<AperturaLineaRequest> requests) {
        return requests == null ? List.of() : requests.stream().map(this::toLinea).toList();
    }

    public AperturaLineaResponse toLineaResponse(AsientoAperturaLinea linea) {
        return new AperturaLineaResponse(linea.numeroCuenta(), linea.nombreCuenta(),
                linea.debita(), linea.importe());
    }

    public AperturaResponse toResponse(AsientoAperturaResultado resultado) {
        return new AperturaResponse(resultado.fecha(), resultado.orden(), resultado.vinculo(),
                resultado.totalDebe(), resultado.totalHaber(), resultado.cuadra(),
                resultado.lineas().stream().map(this::toLineaResponse).toList());
    }
}
