package um.tesoreria.core.hexagonal.contable.balance.domain.model;

public record MayorErrorResponse(int status, String error, String codigo, String message) {
}
