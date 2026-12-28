package um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.out;

import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloEstado;

public interface RegistroHistorialUbicacionArticuloPort {
    void registrarAlta(String entidad, String clave, UbicacionArticuloEstado estado);

    void registrarEdicion(String entidad, String clave, UbicacionArticuloEstado anterior,
                          UbicacionArticuloEstado nuevo);

    void registrarBaja(String entidad, String clave, UbicacionArticuloEstado estado);
}
