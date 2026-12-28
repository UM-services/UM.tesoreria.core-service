package um.tesoreria.core.hexagonal.compras.articulo.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ArticuloUbicacionGateway;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.in.DeleteUbicacionArticulosByArticuloResultUseCase;

@Component
@RequiredArgsConstructor
public class ArticuloUbicacionGatewayAdapter implements ArticuloUbicacionGateway {

    private final DeleteUbicacionArticulosByArticuloResultUseCase deleteUbicacionArticulosByArticuloResultUseCase;

    @Override
    public Resultado eliminarVinculos(Long articuloId) {
        var resultado = deleteUbicacionArticulosByArticuloResultUseCase.eliminarPorArticulo(articuloId);
        if (resultado.eliminado()) {
            return Resultado.ok();
        }
        return Resultado.conflicto(resultado.reintentable(), resultado.bloqueado());
    }
}
