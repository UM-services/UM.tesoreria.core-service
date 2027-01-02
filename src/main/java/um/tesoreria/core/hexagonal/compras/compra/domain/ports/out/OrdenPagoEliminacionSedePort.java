package um.tesoreria.core.hexagonal.compras.compra.domain.ports.out;

/** Alcance por sede de la eliminación: el listado se acota a la sede y cada baja se valida contra ella. */
public interface OrdenPagoEliminacionSedePort {

    /** Sede a la que se acota el listado; {@code null} cuando el usuario ve todas. */
    Integer resolverGeografica(Long userId);

    /** Rechaza si el usuario no tiene alcance sobre la sede. */
    void validarGeografica(Long userId, Integer geograficaId);
}
