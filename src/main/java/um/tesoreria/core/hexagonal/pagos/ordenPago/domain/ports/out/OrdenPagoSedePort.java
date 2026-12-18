package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out;

/** Alcance por sede del usuario: lectura acotada a su sede y escritura sólo para usuarios centrales. */
public interface OrdenPagoSedePort {

    /** Sede a la que se acota la consulta; {@code null} cuando el usuario ve todas. */
    Integer resolverGeografica(Long userId);

    void validarAlcanceGlobal(Long userId);
}
