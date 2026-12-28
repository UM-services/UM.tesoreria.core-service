package um.tesoreria.core.hexagonal.compras.costoParameter.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.costoParameter.domain.model.CostoParameter;
import um.tesoreria.core.hexagonal.compras.costoParameter.infrastructure.web.dto.CostoParameterResponse;

import java.util.List;

@Component
public class CostoParameterDtoMapper {

    public CostoParameterResponse toResponse(CostoParameter model) {
        return new CostoParameterResponse(
                model.articulos().stream().map(this::toDto).toList(),
                model.comprobantes().stream().map(c -> new CostoParameterResponse.ComprobanteResponse(
                        c.comprobanteId(), c.descripcion(), c.tipoTransaccionId(), c.ordenPago(),
                        c.aplicaPendiente(), c.cuentaCorriente(), c.debita(), c.diasVigencia(),
                        c.facturacionElectronica(), c.comprobanteAfipId(), c.puntoVenta(),
                        c.letraComprobante())).toList(),
                model.ubicacions().stream().map(this::toDto).toList(),
                model.ubicacionArticulos().stream().map(this::toDto).toList());
    }

    private CostoParameterResponse.CuentaResponse toDto(CostoParameter.CuentaItem c) {
        if (c == null) {
            return null;
        }
        return new CostoParameterResponse.CuentaResponse(c.numeroCuenta(), c.nombre(), c.integradora(),
                c.grado(), c.grado1(), c.grado2(), c.grado3(), c.grado4(), c.geograficaId(),
                c.fechaBloqueo(), c.visible(), c.cuentaContableId(), c.created(), c.updated());
    }

    private CostoParameterResponse.ArticuloResponse toDto(CostoParameter.ArticuloItem a) {
        if (a == null) {
            return null;
        }
        return new CostoParameterResponse.ArticuloResponse(a.articuloId(), a.nombre(), a.descripcion(),
                a.unidad(), a.precio(), a.inventariable(), a.stockMinimo(), a.numeroCuenta(), a.tipo(),
                a.directo(), a.habilitado(), toDto(a.cuenta()));
    }

    private CostoParameterResponse.UbicacionResponse toDto(CostoParameter.UbicacionItem u) {
        if (u == null) {
            return null;
        }
        return new CostoParameterResponse.UbicacionResponse(u.ubicacionId(), u.nombre(),
                u.dependenciaId(), u.geograficaId());
    }

    private CostoParameterResponse.UbicacionArticuloResponse toDto(CostoParameter.UbicacionArticuloItem ua) {
        return new CostoParameterResponse.UbicacionArticuloResponse(ua.ubicacionArticuloId(),
                ua.ubicacionId(), ua.articuloId(), ua.numeroCuenta(), toDto(ua.ubicacion()),
                toDto(ua.articulo()), toDto(ua.cuenta()));
    }
}
