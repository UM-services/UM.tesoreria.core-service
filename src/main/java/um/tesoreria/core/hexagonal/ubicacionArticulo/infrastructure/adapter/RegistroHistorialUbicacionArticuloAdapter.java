package um.tesoreria.core.hexagonal.ubicacionArticulo.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.gestion.escrituraHistorial.domain.ports.in.RegistrarEscrituraHistorialUseCase;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloEstado;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.out.RegistroHistorialUbicacionArticuloPort;

@Component
@RequiredArgsConstructor
public class RegistroHistorialUbicacionArticuloAdapter implements RegistroHistorialUbicacionArticuloPort {

    private final RegistrarEscrituraHistorialUseCase registrarEscrituraHistorialUseCase;

    @Override
    public void registrarAlta(String entidad, String clave, UbicacionArticuloEstado estado) {
        registrarEscrituraHistorialUseCase.registrarAlta(entidad, clave, estado);
    }

    @Override
    public void registrarEdicion(String entidad, String clave, UbicacionArticuloEstado anterior,
                                 UbicacionArticuloEstado nuevo) {
        registrarEscrituraHistorialUseCase.registrarEdicion(entidad, clave, anterior, nuevo);
    }

    @Override
    public void registrarBaja(String entidad, String clave, UbicacionArticuloEstado estado) {
        registrarEscrituraHistorialUseCase.registrarBaja(entidad, clave, estado);
    }
}
