package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.exception;

public class ProveedorArticuloTrackException extends RuntimeException {

    public ProveedorArticuloTrackException(Long proveedorArticuloTrackId) {
        super("No existe ProveedorArticuloTrack con ID " + proveedorArticuloTrackId);
    }
}
