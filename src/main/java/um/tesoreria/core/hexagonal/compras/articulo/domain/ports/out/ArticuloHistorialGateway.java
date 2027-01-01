package um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out;

public interface ArticuloHistorialGateway {

    void registrarAlta(String entidad, String entidadClave, Object valorNuevo);

    void registrarEdicion(String entidad, String entidadClave, Object valorAnterior, Object valorNuevo);

    void registrarBaja(String entidad, String entidadClave, Object valorAnterior);
}
