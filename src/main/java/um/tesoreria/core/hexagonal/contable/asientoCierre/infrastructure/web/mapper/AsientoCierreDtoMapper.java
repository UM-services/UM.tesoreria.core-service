package um.tesoreria.core.hexagonal.contable.asientoCierre.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.AsientoCierreLinea;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.AsientoCierreResultado;
import um.tesoreria.core.hexagonal.contable.asientoCierre.infrastructure.web.dto.CierreLineaRequest;
import um.tesoreria.core.hexagonal.contable.asientoCierre.infrastructure.web.dto.CierreLineaResponse;
import um.tesoreria.core.hexagonal.contable.asientoCierre.infrastructure.web.dto.CierreResponse;

import java.util.List;

@Component
public class AsientoCierreDtoMapper {

    public AsientoCierreLinea toLinea(CierreLineaRequest request) {
        return new AsientoCierreLinea(request.numeroCuenta(), null, request.debita(), request.importe());
    }

    public List<AsientoCierreLinea> toLineas(List<CierreLineaRequest> requests) {
        return requests == null ? List.of() : requests.stream().map(this::toLinea).toList();
    }

    public CierreLineaResponse toLineaResponse(AsientoCierreLinea linea) {
        return new CierreLineaResponse(linea.numeroCuenta(), linea.nombreCuenta(),
                linea.debita(), linea.importe());
    }

    public CierreResponse toResponse(AsientoCierreResultado resultado) {
        return new CierreResponse(resultado.fecha(), resultado.orden(), resultado.vinculo(),
                resultado.totalDebe(), resultado.totalHaber(), resultado.cuadra(),
                resultado.lineas().stream().map(this::toLineaResponse).toList());
    }
}
