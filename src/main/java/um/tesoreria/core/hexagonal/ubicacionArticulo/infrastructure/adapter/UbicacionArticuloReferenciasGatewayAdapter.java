package um.tesoreria.core.hexagonal.ubicacionArticulo.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetArticuloByIdUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.dependencias.ubicacion.domain.ports.in.GetUbicacionByIdUseCase;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticulo;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloArticulo;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloCuenta;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloDetalle;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloUbicacion;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.out.UbicacionArticuloReferenciasGateway;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UbicacionArticuloReferenciasGatewayAdapter implements UbicacionArticuloReferenciasGateway {

    private final GetUbicacionByIdUseCase getUbicacionByIdUseCase;
    private final GetArticuloByIdUseCase getArticuloByIdUseCase;
    private final GetCuentaByNumeroCuentaUseCase getCuentaByNumeroCuentaUseCase;

    @Override
    public Optional<UbicacionArticuloUbicacion> findUbicacion(Integer ubicacionId) {
        if (ubicacionId == null) {
            return Optional.empty();
        }
        return getUbicacionByIdUseCase.getUbicacionById(ubicacionId)
                .map(ubicacion -> UbicacionArticuloUbicacion.builder()
                        .ubicacionId(ubicacion.getUbicacionId())
                        .nombre(ubicacion.getNombre())
                        .dependenciaId(ubicacion.getDependenciaId())
                        .geograficaId(ubicacion.getGeograficaId())
                        .build());
    }

    @Override
    public Optional<UbicacionArticuloArticulo> findArticulo(Long articuloId) {
        if (articuloId == null) {
            return Optional.empty();
        }
        return getArticuloByIdUseCase.getArticuloById(articuloId)
                .map(articulo -> {
                    UbicacionArticuloCuenta cuenta = null;
                    var cuentaOrigen = articulo.getCuenta();
                    if (cuentaOrigen != null) {
                        cuenta = UbicacionArticuloCuenta.builder()
                                .numeroCuenta(cuentaOrigen.getNumeroCuenta())
                                .nombre(cuentaOrigen.getNombre())
                                .integradora(cuentaOrigen.getIntegradora())
                                .grado(cuentaOrigen.getGrado())
                                .grado1(cuentaOrigen.getGrado1())
                                .grado2(cuentaOrigen.getGrado2())
                                .grado3(cuentaOrigen.getGrado3())
                                .grado4(cuentaOrigen.getGrado4())
                                .geograficaId(cuentaOrigen.getGeograficaId())
                                .fechaBloqueo(cuentaOrigen.getFechaBloqueo())
                                .visible(cuentaOrigen.getVisible())
                                .cuentaContableId(cuentaOrigen.getCuentaContableId())
                                .created(cuentaOrigen.getCreated())
                                .updated(cuentaOrigen.getUpdated())
                                .build();
                    }
                    return UbicacionArticuloArticulo.builder()
                            .articuloId(articulo.getArticuloId())
                            .nombre(articulo.getNombre())
                            .descripcion(articulo.getDescripcion())
                            .unidad(articulo.getUnidad())
                            .precio(articulo.getPrecio())
                            .inventariable(articulo.getInventariable())
                            .stockMinimo(articulo.getStockMinimo())
                            .numeroCuenta(articulo.getNumeroCuenta())
                            .tipo(articulo.getTipo())
                            .directo(articulo.getDirecto())
                            .habilitado(articulo.getHabilitado())
                            .cuenta(cuenta)
                            .build();
                });
    }

    @Override
    public Optional<UbicacionArticuloCuenta> findCuenta(BigDecimal numeroCuenta) {
        if (numeroCuenta == null) {
            return Optional.empty();
        }
        return getCuentaByNumeroCuentaUseCase.getCuentaByNumeroCuenta(numeroCuenta)
                .map(cuenta -> UbicacionArticuloCuenta.builder()
                        .numeroCuenta(cuenta.getNumeroCuenta())
                        .nombre(cuenta.getNombre())
                        .integradora(cuenta.getIntegradora())
                        .grado(cuenta.getGrado())
                        .grado1(cuenta.getGrado1())
                        .grado2(cuenta.getGrado2())
                        .grado3(cuenta.getGrado3())
                        .grado4(cuenta.getGrado4())
                        .geograficaId(cuenta.getGeograficaId())
                        .fechaBloqueo(cuenta.getFechaBloqueo())
                        .visible(cuenta.getVisible())
                        .cuentaContableId(cuenta.getCuentaContableId())
                        .created(cuenta.getCreated())
                        .updated(cuenta.getUpdated())
                        .build());
    }

    @Override
    public UbicacionArticuloDetalle completar(UbicacionArticulo ubicacionArticulo) {
        if (ubicacionArticulo == null) {
            return null;
        }
        return UbicacionArticuloDetalle.builder()
                .ubicacionArticuloId(ubicacionArticulo.getUbicacionArticuloId())
                .ubicacionId(ubicacionArticulo.getUbicacionId())
                .articuloId(ubicacionArticulo.getArticuloId())
                .numeroCuenta(ubicacionArticulo.getNumeroCuenta())
                .ubicacion(findUbicacion(ubicacionArticulo.getUbicacionId()).orElse(null))
                .articulo(findArticulo(ubicacionArticulo.getArticuloId()).orElse(null))
                .cuenta(findCuenta(ubicacionArticulo.getNumeroCuenta()).orElse(null))
                .build();
    }

    @Override
    public List<UbicacionArticuloDetalle> completar(List<UbicacionArticulo> ubicacionArticulos) {
        if (ubicacionArticulos == null) {
            return List.of();
        }
        Map<Integer, Optional<UbicacionArticuloUbicacion>> ubicaciones = new HashMap<>();
        Map<Long, Optional<UbicacionArticuloArticulo>> articulos = new HashMap<>();
        Map<BigDecimal, Optional<UbicacionArticuloCuenta>> cuentas = new HashMap<>();
        List<UbicacionArticuloDetalle> detalles = new ArrayList<>(ubicacionArticulos.size());
        for (UbicacionArticulo ubicacionArticulo : ubicacionArticulos) {
            UbicacionArticuloUbicacion ubicacion = null;
            if (ubicacionArticulo.getUbicacionId() != null) {
                ubicacion = ubicaciones.computeIfAbsent(ubicacionArticulo.getUbicacionId(), this::findUbicacion)
                        .orElse(null);
            }
            UbicacionArticuloArticulo articulo = null;
            if (ubicacionArticulo.getArticuloId() != null) {
                articulo = articulos.computeIfAbsent(ubicacionArticulo.getArticuloId(), this::findArticulo)
                        .orElse(null);
            }
            UbicacionArticuloCuenta cuenta = null;
            if (ubicacionArticulo.getNumeroCuenta() != null) {
                cuenta = cuentas.computeIfAbsent(ubicacionArticulo.getNumeroCuenta(), this::findCuenta)
                        .orElse(null);
            }
            detalles.add(UbicacionArticuloDetalle.builder()
                    .ubicacionArticuloId(ubicacionArticulo.getUbicacionArticuloId())
                    .ubicacionId(ubicacionArticulo.getUbicacionId())
                    .articuloId(ubicacionArticulo.getArticuloId())
                    .numeroCuenta(ubicacionArticulo.getNumeroCuenta())
                    .ubicacion(ubicacion)
                    .articulo(articulo)
                    .cuenta(cuenta)
                    .build());
        }
        return detalles;
    }
}
