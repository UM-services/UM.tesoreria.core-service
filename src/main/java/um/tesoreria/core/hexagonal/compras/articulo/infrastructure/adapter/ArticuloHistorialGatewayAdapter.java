package um.tesoreria.core.hexagonal.compras.articulo.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ArticuloHistorialGateway;
import um.tesoreria.core.hexagonal.gestion.escrituraHistorial.domain.ports.in.RegistrarEscrituraHistorialUseCase;

@Component
@RequiredArgsConstructor
public class ArticuloHistorialGatewayAdapter implements ArticuloHistorialGateway {

    private final RegistrarEscrituraHistorialUseCase registrarEscrituraHistorialUseCase;

    @Override
    public void registrarAlta(String entidad, String entidadClave, Object valorNuevo) {
        registrarEscrituraHistorialUseCase.registrarAlta(entidad, entidadClave, valorNuevo);
    }

    @Override
    public void registrarEdicion(String entidad, String entidadClave, Object valorAnterior, Object valorNuevo) {
        registrarEscrituraHistorialUseCase.registrarEdicion(entidad, entidadClave, valorAnterior, valorNuevo);
    }

    @Override
    public void registrarBaja(String entidad, String entidadClave, Object valorAnterior) {
        registrarEscrituraHistorialUseCase.registrarBaja(entidad, entidadClave, valorAnterior);
    }
}
