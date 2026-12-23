package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

import java.time.LocalDate;

/**
 * Filtros del listado de órdenes de pago (legacy `frmListadoOrdenesPago`). Sólo el ejercicio
 * es obligatorio; {@code geograficaId} lo resuelve el servidor según la sede del usuario.
 */
public record OrdenPagoFiltro(Integer ejercicioId,
                              Integer proveedorId,
                              LocalDate desde,
                              LocalDate hasta,
                              Long numeroValor,
                              String texto,
                              Integer geograficaId) {

    public OrdenPagoFiltro conGeografica(Integer geografica) {
        return new OrdenPagoFiltro(ejercicioId, proveedorId, desde, hasta, numeroValor, texto, geografica);
    }
}
