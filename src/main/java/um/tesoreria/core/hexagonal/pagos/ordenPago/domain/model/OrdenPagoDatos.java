package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model;

/** Datos descriptivos editables de una orden de pago: no tienen efecto contable. */
public record OrdenPagoDatos(String nombreBeneficiario, String concepto) {
}
