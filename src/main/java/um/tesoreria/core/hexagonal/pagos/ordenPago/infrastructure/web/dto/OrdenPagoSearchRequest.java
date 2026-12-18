package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto;

import java.time.LocalDate;

/** Filtros del listado; sólo {@code ejercicioId} es obligatorio. */
public record OrdenPagoSearchRequest(Integer ejercicioId,
                                     Integer proveedorId,
                                     LocalDate desde,
                                     LocalDate hasta,
                                     Long numeroValor,
                                     String texto) {
}
