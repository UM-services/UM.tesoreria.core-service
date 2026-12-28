package um.tesoreria.core.hexagonal.compras.costoParameter.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetAllArticulosUseCase;
import um.tesoreria.core.hexagonal.compras.costoParameter.domain.model.CostoParameter;
import um.tesoreria.core.hexagonal.compras.costoParameter.domain.ports.out.CostoParameterGateway;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetAllComprobantesUseCase;
import um.tesoreria.core.hexagonal.dependencias.ubicacion.domain.ports.in.GetAllUbicacionesUseCase;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.in.GetAllUbicacionArticulosUseCase;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CostoParameterGatewayAdapter implements CostoParameterGateway {

    private final GetAllArticulosUseCase getAllArticulosUseCase;
    private final GetAllComprobantesUseCase getAllComprobantesUseCase;
    private final GetAllUbicacionesUseCase getAllUbicacionesUseCase;
    private final GetAllUbicacionArticulosUseCase getAllUbicacionArticulosUseCase;

    @Override
    public CostoParameter findParameters() {
        var articulos = getAllArticulosUseCase.getAllArticulos().stream()
                .map(a -> {
                    CostoParameter.CuentaItem cuenta = null;
                    if (a.getCuenta() != null) {
                        var c = a.getCuenta();
                        cuenta = new CostoParameter.CuentaItem(c.getNumeroCuenta(), c.getNombre(),
                                c.getIntegradora(), c.getGrado(), c.getGrado1(), c.getGrado2(),
                                c.getGrado3(), c.getGrado4(), c.getGeograficaId(), c.getFechaBloqueo(),
                                c.getVisible(), c.getCuentaContableId(), c.getCreated(), c.getUpdated());
                    }
                    return new CostoParameter.ArticuloItem(a.getArticuloId(), a.getNombre(),
                            a.getDescripcion(), a.getUnidad(), a.getPrecio(), a.getInventariable(),
                            a.getStockMinimo(), a.getNumeroCuenta(), a.getTipo(), a.getDirecto(),
                            a.getHabilitado(), cuenta);
                }).toList();
        var comprobantes = getAllComprobantesUseCase.getAllComprobantes().stream()
                .map(c -> new CostoParameter.ComprobanteItem(c.getComprobanteId(), c.getDescripcion(),
                        c.getTipoTransaccionId(), c.getOrdenPago(), c.getAplicaPendiente(),
                        c.getCuentaCorriente(), c.getDebita(), c.getDiasVigencia(),
                        c.getFacturacionElectronica(), c.getComprobanteAfipId(), c.getPuntoVenta(),
                        c.getLetraComprobante()))
                .toList();
        var ubicaciones = getAllUbicacionesUseCase.getAllUbicaciones().stream()
                .map(u -> new CostoParameter.UbicacionItem(u.getUbicacionId(), u.getNombre(),
                        u.getDependenciaId(), u.getGeograficaId()))
                .toList();
        List<CostoParameter.UbicacionArticuloItem> ubicacionArticulos = new ArrayList<>();
        for (var ua : getAllUbicacionArticulosUseCase.getAll()) {
            CostoParameter.UbicacionItem ubicacion = ua.getUbicacion() == null ? null
                    : new CostoParameter.UbicacionItem(ua.getUbicacion().getUbicacionId(),
                    ua.getUbicacion().getNombre(), ua.getUbicacion().getDependenciaId(),
                    ua.getUbicacion().getGeograficaId());
            CostoParameter.ArticuloItem articulo = null;
            if (ua.getArticulo() != null) {
                var a = ua.getArticulo();
                CostoParameter.CuentaItem cuentaArticulo = null;
                if (a.getCuenta() != null) {
                    var c = a.getCuenta();
                    cuentaArticulo = new CostoParameter.CuentaItem(c.getNumeroCuenta(), c.getNombre(),
                            c.getIntegradora(), c.getGrado(), c.getGrado1(), c.getGrado2(),
                            c.getGrado3(), c.getGrado4(), c.getGeograficaId(), c.getFechaBloqueo(),
                            c.getVisible(), c.getCuentaContableId(), c.getCreated(), c.getUpdated());
                }
                articulo = new CostoParameter.ArticuloItem(a.getArticuloId(), a.getNombre(),
                        a.getDescripcion(), a.getUnidad(), a.getPrecio(), a.getInventariable(),
                        a.getStockMinimo(), a.getNumeroCuenta(), a.getTipo(), a.getDirecto(),
                        a.getHabilitado(), cuentaArticulo);
            }
            CostoParameter.CuentaItem cuenta = null;
            if (ua.getCuenta() != null) {
                var c = ua.getCuenta();
                cuenta = new CostoParameter.CuentaItem(c.getNumeroCuenta(), c.getNombre(),
                        c.getIntegradora(), c.getGrado(), c.getGrado1(), c.getGrado2(),
                        c.getGrado3(), c.getGrado4(), c.getGeograficaId(), c.getFechaBloqueo(),
                        c.getVisible(), c.getCuentaContableId(), c.getCreated(), c.getUpdated());
            }
            ubicacionArticulos.add(new CostoParameter.UbicacionArticuloItem(
                    ua.getUbicacionArticuloId(), ua.getUbicacionId(), ua.getArticuloId(),
                    ua.getNumeroCuenta(), ubicacion, articulo, cuenta));
        }
        return new CostoParameter(articulos, comprobantes, ubicaciones, ubicacionArticulos);
    }
}
